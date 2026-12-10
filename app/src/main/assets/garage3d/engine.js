/* Ehliyetim Offline WebGL PBR + glTF/GLB 2.0 3D Studio Engine */
(function () {
  'use strict';

  const canvas = document.getElementById('glcanvas');
  const gl = canvas.getContext('webgl2', { antialias: true, alpha: true, powerPreference: 'high-performance' })
    || canvas.getContext('webgl', { antialias: true, alpha: true })
    || canvas.getContext('experimental-webgl', { antialias: true, alpha: true });

  if (!gl) {
    document.getElementById('fallback').style.display = 'flex';
    return;
  }

  // --- Minimal fast 3D Math (Vec3 & Mat4, column-major) ---
  const V3 = {
    create: (x = 0, y = 0, z = 0) => [x, y, z],
    sub: (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]],
    add: (a, b) => [a[0] + b[0], a[1] + b[1], a[2] + b[2]],
    scale: (a, s) => [a[0] * s, a[1] * s, a[2] * s],
    dot: (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2],
    cross: (a, b) => [
      a[1] * b[2] - a[2] * b[1],
      a[2] * b[0] - a[0] * b[2],
      a[0] * b[1] - a[1] * b[0]
    ],
    len: (a) => Math.hypot(a[0], a[1], a[2]),
    norm: (a) => {
      const l = Math.hypot(a[0], a[1], a[2]) || 1;
      return [a[0] / l, a[1] / l, a[2] / l];
    }
  };

  const M4 = {
    identity: () => new Float32Array([1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]),
    mul: (a, b) => {
      const o = new Float32Array(16);
      for (let c = 0; c < 4; c++) {
        for (let r = 0; r < 4; r++) {
          o[c * 4 + r] =
            a[0 * 4 + r] * b[c * 4 + 0] +
            a[1 * 4 + r] * b[c * 4 + 1] +
            a[2 * 4 + r] * b[c * 4 + 2] +
            a[3 * 4 + r] * b[c * 4 + 3];
        }
      }
      return o;
    },
    translate: (x, y, z) => new Float32Array([1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1]),
    scale: (x, y, z) => new Float32Array([x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1]),
    rotX: (rad) => {
      const c = Math.cos(rad), s = Math.sin(rad);
      return new Float32Array([1, 0, 0, 0, 0, c, s, 0, 0, -s, c, 0, 0, 0, 0, 1]);
    },
    rotY: (rad) => {
      const c = Math.cos(rad), s = Math.sin(rad);
      return new Float32Array([c, 0, -s, 0, 0, 1, 0, 0, s, 0, c, 0, 0, 0, 0, 1]);
    },
    rotZ: (rad) => {
      const c = Math.cos(rad), s = Math.sin(rad);
      return new Float32Array([c, s, 0, 0, -s, c, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]);
    },
    fromQuat: (q) => {
      const [x, y, z, w] = q;
      const x2 = x + x, y2 = y + y, z2 = z + z;
      const xx = x * x2, xy = x * y2, xz = x * z2;
      const yy = y * y2, yz = y * z2, zz = z * z2;
      const wx = w * x2, wy = w * y2, wz = w * z2;
      return new Float32Array([
        1 - (yy + zz), xy + wz, xz - wy, 0,
        xy - wz, 1 - (xx + zz), yz + wx, 0,
        xz + wy, yz - wx, 1 - (xx + yy), 0,
        0, 0, 0, 1
      ]);
    },
    perspective: (fovRad, aspect, near, far) => {
      const f = 1.0 / Math.tan(fovRad / 2);
      const nf = 1 / (near - far);
      return new Float32Array([
        f / aspect, 0, 0, 0,
        0, f, 0, 0,
        0, 0, (far + near) * nf, -1,
        0, 0, 2 * far * near * nf, 0
      ]);
    },
    lookAt: (eye, target, up) => {
      const z = V3.norm(V3.sub(eye, target));
      const x = V3.norm(V3.cross(up, z));
      const y = V3.cross(z, x);
      return new Float32Array([
        x[0], y[0], z[0], 0,
        x[1], y[1], z[1], 0,
        x[2], y[2], z[2], 0,
        -V3.dot(x, eye), -V3.dot(y, eye), -V3.dot(z, eye), 1
      ]);
    },
    transformPoint: (m, p) => {
      const x = p[0], y = p[1], z = p[2];
      const w = m[3] * x + m[7] * y + m[11] * z + m[15] || 1;
      return [
        (m[0] * x + m[4] * y + m[8] * z + m[12]) / w,
        (m[1] * x + m[5] * y + m[9] * z + m[13]) / w,
        (m[2] * x + m[6] * y + m[10] * z + m[14]) / w
      ];
    },
    invert: (m) => {
      const inv = new Float32Array(16);
      inv[0] = m[5]*m[10]*m[15] - m[5]*m[11]*m[14] - m[9]*m[6]*m[15] + m[9]*m[7]*m[14] + m[13]*m[6]*m[11] - m[13]*m[7]*m[10];
      inv[4] = -m[4]*m[10]*m[15] + m[4]*m[11]*m[14] + m[8]*m[6]*m[15] - m[8]*m[7]*m[14] - m[12]*m[6]*m[11] + m[12]*m[7]*m[10];
      inv[8] = m[4]*m[9]*m[15] - m[4]*m[11]*m[13] - m[8]*m[5]*m[15] + m[8]*m[7]*m[13] + m[12]*m[5]*m[11] - m[12]*m[7]*m[9];
      inv[12] = -m[4]*m[9]*m[14] + m[4]*m[10]*m[13] + m[8]*m[5]*m[14] - m[8]*m[6]*m[13] - m[12]*m[5]*m[10] + m[12]*m[6]*m[9];
      inv[1] = -m[1]*m[10]*m[15] + m[1]*m[11]*m[14] + m[9]*m[2]*m[15] - m[9]*m[3]*m[14] - m[13]*m[2]*m[11] + m[13]*m[3]*m[10];
      inv[5] = m[0]*m[10]*m[15] - m[0]*m[11]*m[14] - m[8]*m[2]*m[15] + m[8]*m[3]*m[14] + m[12]*m[2]*m[11] - m[12]*m[3]*m[10];
      inv[9] = -m[0]*m[9]*m[15] + m[0]*m[11]*m[13] + m[8]*m[1]*m[15] - m[8]*m[3]*m[13] - m[12]*m[1]*m[11] + m[12]*m[3]*m[9];
      inv[13] = m[0]*m[9]*m[14] - m[0]*m[10]*m[13] - m[8]*m[1]*m[14] + m[8]*m[2]*m[13] + m[12]*m[1]*m[10] - m[12]*m[2]*m[9];
      inv[2] = m[1]*m[6]*m[15] - m[1]*m[7]*m[14] - m[5]*m[2]*m[15] + m[5]*m[3]*m[14] + m[13]*m[2]*m[7] - m[13]*m[3]*m[6];
      inv[6] = -m[0]*m[6]*m[15] + m[0]*m[7]*m[14] + m[4]*m[2]*m[15] - m[4]*m[3]*m[14] - m[12]*m[2]*m[7] + m[12]*m[3]*m[6];
      inv[10] = m[0]*m[5]*m[15] - m[0]*m[7]*m[13] - m[4]*m[1]*m[15] + m[4]*m[3]*m[13] + m[12]*m[1]*m[7] - m[12]*m[3]*m[5];
      inv[14] = -m[0]*m[5]*m[14] + m[0]*m[6]*m[13] + m[4]*m[1]*m[14] - m[4]*m[2]*m[13] - m[12]*m[1]*m[6] + m[12]*m[2]*m[5];
      inv[3] = -m[1]*m[6]*m[11] + m[1]*m[7]*m[10] + m[5]*m[2]*m[11] - m[5]*m[3]*m[10] - m[9]*m[2]*m[7] + m[9]*m[3]*m[6];
      inv[7] = m[0]*m[6]*m[11] - m[0]*m[7]*m[10] - m[4]*m[2]*m[11] + m[4]*m[3]*m[10] + m[8]*m[2]*m[7] - m[8]*m[3]*m[6];
      inv[11] = -m[0]*m[5]*m[11] + m[0]*m[7]*m[9] + m[4]*m[1]*m[11] - m[4]*m[3]*m[9] - m[8]*m[1]*m[7] + m[8]*m[3]*m[5];
      inv[15] = m[0]*m[5]*m[10] - m[0]*m[6]*m[9] - m[4]*m[1]*m[10] + m[4]*m[2]*m[9] + m[8]*m[1]*m[6] - m[8]*m[2]*m[5];
      let det = m[0]*inv[0] + m[1]*inv[4] + m[2]*inv[8] + m[3]*inv[12];
      if (Math.abs(det) < 1e-8) return M4.identity();
      det = 1.0 / det;
      for (let i = 0; i < 16; i++) inv[i] *= det;
      return inv;
    }
  };

  // --- Studio PBR Shader with ACES Filmic Tone Mapping & Reflective Floor ---
  const VS_SRC = `
    attribute vec3 aPos;
    attribute vec3 aNorm;
    uniform mat4 uModel;
    uniform mat4 uViewProj;
    varying vec3 vWorldPos;
    varying vec3 vWorldNorm;
    void main() {
      vec4 wp = uModel * vec4(aPos, 1.0);
      vWorldPos = wp.xyz;
      vWorldNorm = normalize((uModel * vec4(aNorm, 0.0)).xyz);
      gl_Position = uViewProj * wp;
    }
  `;

  const FS_SRC = `
    precision mediump float;
    varying vec3 vWorldPos;
    varying vec3 vWorldNorm;
    uniform vec3 uCamPos;
    uniform vec3 uBaseColor;
    uniform vec3 uEmissive;
    uniform float uMetallic;
    uniform float uRoughness;
    uniform float uAlpha;
    uniform float uIsFloor;

    vec3 acesFilm(vec3 x) {
      float a = 2.51;
      float b = 0.03;
      float c = 2.43;
      float d = 0.59;
      float e = 0.14;
      return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
    }

    void main() {
      vec3 N = normalize(vWorldNorm);
      if (!gl_FrontFacing) N = -N;
      vec3 V = normalize(uCamPos - vWorldPos);

      if (uIsFloor > 0.5) {
        float dist = length(vWorldPos.xz);
        // Contact shadow beneath car footprint
        float sx = vWorldPos.x / 1.15;
        float sz = vWorldPos.z / 2.25;
        float carShadow = smoothstep(0.55, 1.18, sqrt(sx * sx + sz * sz));
        // Subtle radial studio spotlight + reflective sheen
        float spot = exp(-dist * dist * 0.045);
        float gridX = abs(fract(vWorldPos.x * 0.5 - 0.5) - 0.5) / 0.5;
        float gridZ = abs(fract(vWorldPos.z * 0.5 - 0.5) - 0.5) / 0.5;
        float grid = (smoothstep(0.96, 1.0, gridX) + smoothstep(0.96, 1.0, gridZ)) * 0.05 * spot;
        vec3 floorCol = mix(vec3(0.03, 0.035, 0.05), vec3(0.11, 0.13, 0.18), spot * 0.85);
        floorCol *= mix(0.28, 1.0, carShadow);
        floorCol += vec3(0.18, 0.25, 0.36) * grid;
        float fade = 1.0 - smoothstep(4.5, 11.5, dist);
        gl_FragColor = vec4(acesFilm(floorCol), fade * 0.94);
        return;
      }

      // Studio 3-point + city hemisphere environment lighting
      vec3 L1 = normalize(vec3(4.5, 7.5, 5.0));   // Key warm-white light
      vec3 L2 = normalize(vec3(-5.0, 4.0, -3.5)); // Cool rim light
      vec3 L3 = normalize(vec3(0.0, 6.0, -6.0));  // Back top fill

      float diff1 = max(dot(N, L1), 0.0);
      float diff2 = max(dot(N, L2), 0.0);
      float diff3 = max(dot(N, L3), 0.0);

      vec3 H1 = normalize(L1 + V);
      vec3 H2 = normalize(L2 + V);
      float shininess = mix(120.0, 10.0, clamp(uRoughness, 0.05, 1.0));
      float spec1 = pow(max(dot(N, H1), 0.0), shininess) * mix(0.35, 1.35, uMetallic);
      float spec2 = pow(max(dot(N, H2), 0.0), shininess * 0.7) * 0.45;

      // Procedural city studio reflection (sky gradient + horizon band)
      vec3 R = reflect(-V, N);
      float envMix = smoothstep(-0.2, 0.85, R.y);
      vec3 envColor = mix(vec3(0.08, 0.09, 0.12), vec3(0.42, 0.54, 0.72), envMix);
      float horizonStrip = exp(-abs(R.y - 0.15) * 9.0) * 0.55;
      envColor += vec3(0.65, 0.78, 0.95) * horizonStrip;

      float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.0);
      vec3 ambient = mix(vec3(0.10, 0.11, 0.14), vec3(0.24, 0.28, 0.35), N.y * 0.5 + 0.5);

      vec3 diffuse = uBaseColor * (ambient + diff1 * vec3(1.05, 1.02, 0.98) + diff2 * vec3(0.40, 0.52, 0.70) + diff3 * 0.30);
      vec3 specCol = mix(vec3(1.0), uBaseColor, uMetallic);
      vec3 specular = specCol * (spec1 + spec2) + envColor * (fresnel * 0.45 + uMetallic * (1.0 - uRoughness) * 0.45);

      vec3 color = diffuse * (1.0 - uMetallic * 0.45) + specular + uEmissive;
      color = acesFilm(color);
      color = pow(color, vec3(1.0 / 2.2));
      gl_FragColor = vec4(color, uAlpha);
    }
  `;

  function compileShader(type, src) {
    const s = gl.createShader(type);
    gl.shaderSource(s, src);
    gl.compileShader(s);
    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
      console.error('Shader error:', gl.getShaderInfoLog(s));
    }
    return s;
  }

  const prog = gl.createProgram();
  gl.attachShader(prog, compileShader(gl.VERTEX_SHADER, VS_SRC));
  gl.attachShader(prog, compileShader(gl.FRAGMENT_SHADER, FS_SRC));
  gl.linkProgram(prog);
  gl.useProgram(prog);

  const loc = {
    aPos: gl.getAttribLocation(prog, 'aPos'),
    aNorm: gl.getAttribLocation(prog, 'aNorm'),
    uModel: gl.getUniformLocation(prog, 'uModel'),
    uViewProj: gl.getUniformLocation(prog, 'uViewProj'),
    uCamPos: gl.getUniformLocation(prog, 'uCamPos'),
    uBaseColor: gl.getUniformLocation(prog, 'uBaseColor'),
    uEmissive: gl.getUniformLocation(prog, 'uEmissive'),
    uMetallic: gl.getUniformLocation(prog, 'uMetallic'),
    uRoughness: gl.getUniformLocation(prog, 'uRoughness'),
    uAlpha: gl.getUniformLocation(prog, 'uAlpha'),
    uIsFloor: gl.getUniformLocation(prog, 'uIsFloor')
  };

  // --- Geometry Builders (Box, Cylinder, Wheel/Torus-like) ---
  function makeBox(w, h, d, cx = 0, cy = 0, cz = 0) {
    const hw = w / 2, hh = h / 2, hd = d / 2;
    const faces = [
      { n: [0, 0, 1], v: [[-hw, -hh, hd], [hw, -hh, hd], [hw, hh, hd], [-hw, hh, hd]] },
      { n: [0, 0, -1], v: [[hw, -hh, -hd], [-hw, -hh, -hd], [-hw, hh, -hd], [hw, hh, -hd]] },
      { n: [0, 1, 0], v: [[-hw, hh, hd], [hw, hh, hd], [hw, hh, -hd], [-hw, hh, -hd]] },
      { n: [0, -1, 0], v: [[-hw, -hh, -hd], [hw, -hh, -hd], [hw, -hh, hd], [-hw, -hh, hd]] },
      { n: [1, 0, 0], v: [[hw, -hh, hd], [hw, -hh, -hd], [hw, hh, -hd], [hw, hh, hd]] },
      { n: [-1, 0, 0], v: [[-hw, -hh, -hd], [-hw, -hh, hd], [-hw, hh, hd], [-hw, hh, -hd]] }
    ];
    const pos = [], norm = [], idx = [];
    let base = 0;
    for (const f of faces) {
      for (const v of f.v) {
        pos.push(v[0] + cx, v[1] + cy, v[2] + cz);
        norm.push(f.n[0], f.n[1], f.n[2]);
      }
      idx.push(base, base + 1, base + 2, base, base + 2, base + 3);
      base += 4;
    }
    return { positions: new Float32Array(pos), normals: new Float32Array(norm), indices: new Uint16Array(idx) };
  }

  function makeCylinder(radiusTop, radiusBottom, height, segs = 20, axis = 'y', cx = 0, cy = 0, cz = 0) {
    const pos = [], norm = [], idx = [];
    const hh = height / 2;
    function mapPt(x, y, z) {
      if (axis === 'x') return [y + cx, x + cy, z + cz];
      if (axis === 'z') return [x + cx, z + cy, y + cz];
      return [x + cx, y + cy, z + cz];
    }
    function mapN(x, y, z) {
      if (axis === 'x') return [y, x, z];
      if (axis === 'z') return [x, z, y];
      return [x, y, z];
    }
    // Side
    for (let i = 0; i <= segs; i++) {
      const a = (i / segs) * Math.PI * 2;
      const ca = Math.cos(a), sa = Math.sin(a);
      const pTop = mapPt(ca * radiusTop, hh, sa * radiusTop);
      const pBot = mapPt(ca * radiusBottom, -hh, sa * radiusBottom);
      const n = mapN(ca, 0, sa);
      pos.push(...pTop, ...pBot);
      norm.push(...n, ...n);
    }
    for (let i = 0; i < segs; i++) {
      const a = i * 2;
      idx.push(a, a + 1, a + 2, a + 1, a + 3, a + 2);
    }
    // Caps
    const addCap = (yVal, r, sign) => {
      const centerIdx = pos.length / 3;
      const cp = mapPt(0, yVal, 0);
      const cn = mapN(0, sign, 0);
      pos.push(...cp);
      norm.push(...cn);
      for (let i = 0; i <= segs; i++) {
        const a = (i / segs) * Math.PI * 2;
        const p = mapPt(Math.cos(a) * r, yVal, Math.sin(a) * r);
        pos.push(...p);
        norm.push(...cn);
      }
      for (let i = 0; i < segs; i++) {
        if (sign > 0) idx.push(centerIdx, centerIdx + 1 + i + 1, centerIdx + 1 + i);
        else idx.push(centerIdx, centerIdx + 1 + i, centerIdx + 1 + i + 1);
      }
    };
    addCap(hh, radiusTop, 1);
    addCap(-hh, radiusBottom, -1);
    return { positions: new Float32Array(pos), normals: new Float32Array(norm), indices: new Uint16Array(idx) };
  }

  function mergeGeoms(list) {
    let totalV = 0, totalI = 0;
    for (const g of list) { totalV += g.positions.length / 3; totalI += g.indices.length; }
    const pos = new Float32Array(totalV * 3);
    const norm = new Float32Array(totalV * 3);
    const idx = totalV > 65535 ? new Uint32Array(totalI) : new Uint16Array(totalI);
    let vo = 0, io = 0;
    for (const g of list) {
      pos.set(g.positions, vo * 3);
      norm.set(g.normals, vo * 3);
      for (let k = 0; k < g.indices.length; k++) idx[io + k] = g.indices[k] + vo;
      vo += g.positions.length / 3;
      io += g.indices.length;
    }
    return { positions: pos, normals: norm, indices: idx };
  }

  function hexToRgb(hex) {
    const clean = (hex || '#8899aa').replace('#', '');
    const n = parseInt(clean, 16);
    return [((n >> 16) & 255) / 255, ((n >> 8) & 255) / 255, (n & 255) / 255];
  }

  // --- Scene State ---
  let sceneMeshes = [];
  let floorMesh = null;
  let modelCenter = [0, 0.7, 0];
  let selectedMeshName = null;
  let highlightedMeshes = new Set();
  let xrayMode = false;
  let targetExplode = 0;
  let currentExplode = 0;
  let hingeConfigs = {};
  let openHinges = new Set();
  let hingePhysics = {}; // meshName -> { angle, velocity }
  let flashState = null; // { meshName, colorRgb, endsAt }

  // Camera spherical orbit state
  const cam = {
    azimuth: 0.68,
    polar: 1.18,
    distance: 5.4,
    target: [0, 0.72, 0],
    autoRotate: true,
    anim: null // { startMs, durMs, from, to }
  };

  function createGpuMesh(name, geom, opts = {}) {
    const posBuf = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, posBuf);
    gl.bufferData(gl.ARRAY_BUFFER, geom.positions, gl.STATIC_DRAW);

    const normBuf = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, normBuf);
    gl.bufferData(gl.ARRAY_BUFFER, geom.normals, gl.STATIC_DRAW);

    const idxBuf = gl.createBuffer();
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, idxBuf);
    const useUint32 = geom.indices instanceof Uint32Array;
    gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, geom.indices, gl.STATIC_DRAW);

    // Compute local AABB & bounding sphere for raycasting, explode, and hinges
    const p = geom.positions;
    let minX = Infinity, minY = Infinity, minZ = Infinity;
    let maxX = -Infinity, maxY = -Infinity, maxZ = -Infinity;
    for (let i = 0; i < p.length; i += 3) {
      if (p[i] < minX) minX = p[i]; if (p[i] > maxX) maxX = p[i];
      if (p[i+1] < minY) minY = p[i+1]; if (p[i+1] > maxY) maxY = p[i+1];
      if (p[i+2] < minZ) minZ = p[i+2]; if (p[i+2] > maxZ) maxZ = p[i+2];
    }
    const center = [(minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2];
    const radius = Math.hypot(maxX - minX, maxY - minY, maxZ - minZ) * 0.55;

    return {
      name,
      posBuf,
      normBuf,
      idxBuf,
      positions: geom.positions,
      indices: geom.indices,
      indexCount: geom.indices.length,
      indexType: useUint32 ? gl.UNSIGNED_INT : gl.UNSIGNED_SHORT,
      color: opts.color || [0.7, 0.75, 0.82],
      emissive: opts.emissive || [0, 0, 0],
      metallic: opts.metallic !== undefined ? opts.metallic : 0.35,
      roughness: opts.roughness !== undefined ? opts.roughness : 0.4,
      baseAlpha: opts.alpha !== undefined ? opts.alpha : 1.0,
      isExterior: !!opts.isExterior,
      isSelectable: opts.isSelectable !== false,
      min: [minX, minY, minZ],
      max: [maxX, maxY, maxZ],
      center,
      radius,
      explodeDir: [0, 0, 0],
      worldMatrix: M4.identity(),
      currentAlpha: opts.alpha !== undefined ? opts.alpha : 1.0
    };
  }

  function disposeScene() {
    for (const m of sceneMeshes) {
      gl.deleteBuffer(m.posBuf);
      gl.deleteBuffer(m.normBuf);
      gl.deleteBuffer(m.idxBuf);
    }
    sceneMeshes = [];
    hingePhysics = {};
    selectedMeshName = null;
  }

  // Create reflective studio floor once
  floorMesh = createGpuMesh('__floor__', makeBox(26, 0.02, 26, 0, -0.015, 0), {
    color: [0.08, 0.09, 0.12],
    isSelectable: false
  });

  function finalizeLoadedMeshes() {
    if (sceneMeshes.length === 0) return;
    let minX = Infinity, minY = Infinity, minZ = Infinity;
    let maxX = -Infinity, maxY = -Infinity, maxZ = -Infinity;
    for (const m of sceneMeshes) {
      for (let k = 0; k < 3; k++) {
        if (m.min[k] < [minX, minY, minZ][k]) {
          if (k === 0) minX = m.min[0]; if (k === 1) minY = m.min[1]; if (k === 2) minZ = m.min[2];
        }
        if (m.max[k] > [maxX, maxY, maxZ][k]) {
          if (k === 0) maxX = m.max[0]; if (k === 1) maxY = m.max[1]; if (k === 2) maxZ = m.max[2];
        }
      }
    }
    modelCenter = [(minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2];

    // Precompute radial explode direction per mesh
    for (const m of sceneMeshes) {
      const d = V3.sub(m.center, modelCenter);
      const len = V3.len(d);
      if (len < 0.05) {
        m.explodeDir = [0, 0.5, 0];
      } else {
        const n = V3.scale(d, 1 / len);
        // Keep vertical offset slightly lifted so exploded meshes don't sink under floor
        m.explodeDir = [n[0], Math.max(n[1], -0.08) + 0.18, n[2]];
      }
    }

    const selectableNames = sceneMeshes.filter(m => m.isSelectable).map(m => m.name);
    if (window.EhliyetimBridge && window.EhliyetimBridge.onMeshesLoaded) {
      window.EhliyetimBridge.onMeshesLoaded(JSON.stringify(selectableNames));
    }
  }

  // --- Built-in Detailed Pre-Mapped Procedural 3D Sedan ---
  function buildProceduralCar() {
    disposeScene();
    const paint = hexToRgb('#1D6FE2');      // Sleek metallic cobalt blue
    const paintDark = hexToRgb('#1557B8');
    const glass = hexToRgb('#7EAAD8');
    const darkMetal = hexToRgb('#2A2E38');
    const alu = hexToRgb('#B8C2CE');
    const rubber = hexToRgb('#181A1F');
    const redAccent = hexToRgb('#E83B30');
    const copper = hexToRgb('#C87D3A');
    const yellowCap = hexToRgb('#F5C518');

    const add = (name, geom, opts) => sceneMeshes.push(createGpuMesh(name, geom, opts));

    // 1. Structural lower chassis frame & roof greenhouse (exterior body shell)
    add('govde_sasi', mergeGeoms([
      makeBox(1.76, 0.14, 4.05, 0, 0.34, 0),            // floorpan
      makeBox(1.80, 0.44, 0.85, 0, 0.62, -1.55),        // front fenders left/right frame
      makeBox(0.18, 0.44, 1.35, -0.82, 0.62, 1.25),     // rear left fender
      makeBox(0.18, 0.44, 1.35, 0.82, 0.62, 1.25),      // rear right fender
      makeBox(1.52, 0.08, 1.55, 0, 1.38, 0.18),         // roof panel
      makeBox(0.10, 0.56, 0.12, -0.74, 1.10, -0.45),    // A-pillar L
      makeBox(0.10, 0.56, 0.12, 0.74, 1.10, -0.45),     // A-pillar R
      makeBox(0.10, 0.54, 0.14, -0.74, 1.10, 0.92),     // C-pillar L
      makeBox(0.10, 0.54, 0.14, 0.74, 1.10, 0.92)       // C-pillar R
    ]), { color: paint, metallic: 0.68, roughness: 0.24, isExterior: true, isSelectable: false });

    // Windshield & Rear Glass (semi-transparent)
    add('on_cam_govde', mergeGeoms([
      makeBox(1.46, 0.46, 0.05, 0, 1.12, -0.58),
      makeBox(1.44, 0.42, 0.05, 0, 1.12, 1.05)
    ]), { color: glass, metallic: 0.2, roughness: 0.08, alpha: 0.38, isExterior: true, isSelectable: false });

    // 2. Hinged Kaporta Panels (Hood, Trunk, Doors, Bumpers, Mirrors, Wiper)
    add('kaput_panel', makeBox(1.58, 0.07, 1.24, 0, 0.88, -1.32), {
      color: paint, metallic: 0.72, roughness: 0.22, isExterior: true
    });
    add('bagaj_kapagi', makeBox(1.54, 0.08, 0.86, 0, 0.92, 1.56), {
      color: paint, metallic: 0.72, roughness: 0.22, isExterior: true
    });
    add('sol_on_kapi', mergeGeoms([
      makeBox(0.08, 0.52, 1.32, -0.88, 0.66, 0.02),
      makeBox(0.05, 0.36, 1.12, -0.85, 1.10, 0.08)
    ]), { color: paintDark, metallic: 0.70, roughness: 0.24, isExterior: true });
    add('sag_on_kapi', mergeGeoms([
      makeBox(0.08, 0.52, 1.32, 0.88, 0.66, 0.02),
      makeBox(0.05, 0.36, 1.12, 0.85, 1.10, 0.08)
    ]), { color: paintDark, metallic: 0.70, roughness: 0.24, isExterior: true });

    add('on_tampon', makeBox(1.86, 0.32, 0.28, 0, 0.42, -2.06), {
      color: paint, metallic: 0.62, roughness: 0.28, isExterior: true
    });
    add('arka_tampon', makeBox(1.86, 0.34, 0.26, 0, 0.44, 2.08), {
      color: paint, metallic: 0.62, roughness: 0.28, isExterior: true
    });
    add('sol_ayna', makeBox(0.22, 0.12, 0.14, -1.00, 0.94, -0.50), {
      color: paint, metallic: 0.65, roughness: 0.25, isExterior: true
    });
    add('sag_ayna', makeBox(0.22, 0.12, 0.14, 1.00, 0.94, -0.50), {
      color: paint, metallic: 0.65, roughness: 0.25, isExterior: true
    });
    add('on_silecek', mergeGeoms([
      makeBox(0.56, 0.025, 0.03, -0.30, 0.94, -0.66),
      makeBox(0.56, 0.025, 0.03, 0.30, 0.94, -0.66)
    ]), { color: rubber, metallic: 0.2, roughness: 0.6, isExterior: false });

    // 3. Lighting (Headlights, Fog lights, Tail/Stop lights, Turn signals)
    add('sol_far', makeBox(0.36, 0.14, 0.14, -0.62, 0.68, -2.01), {
      color: [0.96, 0.98, 1.0], emissive: [0.55, 0.68, 0.90], metallic: 0.1, roughness: 0.1
    });
    add('sag_far', makeBox(0.36, 0.14, 0.14, 0.62, 0.68, -2.01), {
      color: [0.96, 0.98, 1.0], emissive: [0.55, 0.68, 0.90], metallic: 0.1, roughness: 0.1
    });
    add('on_sis_fari', mergeGeoms([
      makeBox(0.22, 0.08, 0.08, -0.64, 0.36, -2.18),
      makeBox(0.22, 0.08, 0.08, 0.64, 0.36, -2.18)
    ]), { color: [1.0, 0.96, 0.78], emissive: [0.45, 0.42, 0.20], metallic: 0.1, roughness: 0.15 });
    add('on_sinyal_lambasi', mergeGeoms([
      makeBox(0.14, 0.10, 0.12, -0.84, 0.68, -1.98),
      makeBox(0.14, 0.10, 0.12, 0.84, 0.68, -1.98)
    ]), { color: [1.0, 0.62, 0.04], emissive: [0.65, 0.35, 0.0], metallic: 0.1, roughness: 0.15 });
    add('arka_stop_lambasi', mergeGeoms([
      makeBox(0.42, 0.14, 0.12, -0.64, 0.72, 2.04),
      makeBox(0.42, 0.14, 0.12, 0.64, 0.72, 2.04)
    ]), { color: [0.95, 0.12, 0.10], emissive: [0.75, 0.06, 0.05], metallic: 0.1, roughness: 0.15 });

    // 4. Engine Bay & Mechanical Core (visible under hood & in X-ray!)
    add('motor_blogu_govde', makeBox(0.56, 0.34, 0.58, 0.0, 0.56, -1.28), {
      color: alu, metallic: 0.78, roughness: 0.34
    });
    add('silindir_kapagi_ust', makeBox(0.52, 0.12, 0.54, 0.0, 0.78, -1.28), {
      color: hexToRgb('#D5DCE4'), metallic: 0.82, roughness: 0.25
    });
    add('buji_seti', mergeGeoms([
      makeCylinder(0.024, 0.024, 0.11, 10, 'y', -0.15, 0.85, -1.28),
      makeCylinder(0.024, 0.024, 0.11, 10, 'y', -0.05, 0.85, -1.28),
      makeCylinder(0.024, 0.024, 0.11, 10, 'y', 0.05, 0.85, -1.28),
      makeCylinder(0.024, 0.024, 0.11, 10, 'y', 0.15, 0.85, -1.28)
    ]), { color: [0.95, 0.95, 0.97], metallic: 0.4, roughness: 0.2 });

    add('yag_karteri_alt', makeBox(0.52, 0.12, 0.52, 0.0, 0.33, -1.28), {
      color: darkMetal, metallic: 0.65, roughness: 0.42
    });
    add('yag_cubugu_sari', makeCylinder(0.022, 0.022, 0.30, 10, 'y', 0.32, 0.72, -1.22), {
      color: yellowCap, metallic: 0.1, roughness: 0.4
    });
    add('radyator_petek', makeBox(0.96, 0.40, 0.09, 0.0, 0.56, -1.84), {
      color: hexToRgb('#8C99A8'), metallic: 0.80, roughness: 0.35
    });
    add('radyator_fani_pervane', makeCylinder(0.18, 0.18, 0.06, 16, 'z', 0.0, 0.56, -1.75), {
      color: darkMetal, metallic: 0.35, roughness: 0.45
    });
    add('termostat_govde', makeCylinder(0.065, 0.065, 0.12, 12, 'z', -0.22, 0.70, -1.62), {
      color: copper, metallic: 0.75, roughness: 0.3
    });
    add('su_pompasi_devirdaim', makeCylinder(0.08, 0.08, 0.12, 14, 'z', 0.24, 0.56, -1.62), {
      color: alu, metallic: 0.82, roughness: 0.28
    });
    add('hava_filtresi_kutu', makeBox(0.32, 0.18, 0.32, 0.50, 0.72, -1.36), {
      color: hexToRgb('#24272E'), metallic: 0.15, roughness: 0.65
    });
    add('cam_suyu_deposu', makeBox(0.18, 0.22, 0.18, 0.58, 0.64, -1.72), {
      color: hexToRgb('#5AC8FA'), metallic: 0.1, roughness: 0.2, alpha: 0.85
    });
    add('fren_hidroligi_kabi', makeCylinder(0.065, 0.065, 0.14, 12, 'y', -0.44, 0.78, -0.94), {
      color: hexToRgb('#F2D479'), metallic: 0.1, roughness: 0.3
    });

    // Electrical System
    add('aku_batarya', mergeGeoms([
      makeBox(0.28, 0.22, 0.22, -0.54, 0.68, -1.52),
      makeCylinder(0.025, 0.025, 0.05, 8, 'y', -0.60, 0.81, -1.52),
      makeCylinder(0.025, 0.025, 0.05, 8, 'y', -0.48, 0.81, -1.52)
    ]), { color: hexToRgb('#1E222A'), metallic: 0.2, roughness: 0.5 });
    add('alternator_sarj', makeCylinder(0.10, 0.10, 0.16, 14, 'z', -0.38, 0.62, -1.24), {
      color: hexToRgb('#CBD4DF'), metallic: 0.85, roughness: 0.25
    });
    add('mars_motoru_silindir', makeCylinder(0.075, 0.075, 0.22, 12, 'z', -0.34, 0.44, -1.04), {
      color: hexToRgb('#555E6B'), metallic: 0.75, roughness: 0.35
    });

    // Drivetrain & Exhaust & Fuel
    add('sanziman_kutusu', makeBox(0.36, 0.28, 0.46, 0.0, 0.46, -0.74), {
      color: alu, metallic: 0.75, roughness: 0.35
    });
    add('kardan_mili_saft', makeCylinder(0.045, 0.045, 1.65, 12, 'z', 0.0, 0.36, 0.32), {
      color: hexToRgb('#7C8594'), metallic: 0.82, roughness: 0.3
    });
    add('diferansiyel_arka', makeBox(0.30, 0.24, 0.28, 0.0, 0.36, 1.28), {
      color: darkMetal, metallic: 0.72, roughness: 0.38
    });
    add('yakit_deposu_arka', makeBox(0.86, 0.24, 0.56, 0.0, 0.46, 1.42), {
      color: hexToRgb('#3A4352'), metallic: 0.45, roughness: 0.45
    });
    add('egzoz_manifoldu_boru', makeCylinder(0.05, 0.05, 0.54, 10, 'z', 0.34, 0.48, -1.05), {
      color: copper, metallic: 0.78, roughness: 0.35
    });
    add('katalitik_konvertor_orta', makeCylinder(0.085, 0.085, 0.46, 14, 'z', 0.32, 0.30, 0.10), {
      color: hexToRgb('#A89B8C'), metallic: 0.78, roughness: 0.38
    });
    add('egzoz_susturucu_arka', makeBox(0.24, 0.16, 0.54, 0.44, 0.28, 1.68), {
      color: alu, metallic: 0.82, roughness: 0.26
    });
    add('direksiyon_kutusu_alt', makeBox(0.88, 0.08, 0.10, 0.0, 0.36, -1.46), {
      color: hexToRgb('#646D7A'), metallic: 0.75, roughness: 0.35
    });

    // 5. Wheels, Rims, Brakes & Suspension
    const wheelCoords = [
      { x: -0.92, z: -1.32, key: 'sol_on', front: true },
      { x: 0.92, z: -1.32, key: 'sag_on', front: true },
      { x: -0.92, z: 1.28, key: 'sol_arka', front: false },
      { x: 0.92, z: 1.28, key: 'sag_arka', front: false }
    ];
    for (const w of wheelCoords) {
      add(`${w.key}_lastik`, makeCylinder(0.35, 0.35, 0.24, 24, 'x', w.x, 0.35, w.z), {
        color: rubber, metallic: 0.08, roughness: 0.85
      });
      if (w.front) {
        add(`${w.key}_jant`, makeCylinder(0.22, 0.22, 0.255, 16, 'x', w.x, 0.35, w.z), {
          color: hexToRgb('#DCE3EC'), metallic: 0.9, roughness: 0.18
        });
        const innerX = w.x > 0 ? w.x - 0.14 : w.x + 0.14;
        add(`${w.key}_fren_diski`, makeCylinder(0.18, 0.18, 0.04, 18, 'x', innerX, 0.35, w.z), {
          color: hexToRgb('#C5CDD6'), metallic: 0.88, roughness: 0.22
        });
        add(`${w.key}_kaliper`, makeBox(0.08, 0.13, 0.10, innerX, 0.42, w.z + 0.10), {
          color: redAccent, metallic: 0.45, roughness: 0.32
        });
        add(`${w.key}_amortisor`, makeCylinder(0.036, 0.036, 0.38, 12, 'y', innerX * 0.92, 0.62, w.z), {
          color: hexToRgb('#2F3744'), metallic: 0.72, roughness: 0.3
        });
      }
    }
    add('sol_on_yay', makeCylinder(0.068, 0.068, 0.26, 14, 'y', -0.72, 0.64, -1.32), {
      color: hexToRgb('#FF9F0A'), metallic: 0.55, roughness: 0.32
    });

    // 6. Interior Cabin (Dashboard, Steering/Airbag, Seatbelt, Handbrake)
    add('gosterge_paneli_ic', makeBox(1.38, 0.24, 0.36, 0.0, 0.86, -0.56), {
      color: hexToRgb('#22262F'), metallic: 0.18, roughness: 0.55
    });
    add('direksiyon_hava_yastigi', makeCylinder(0.16, 0.16, 0.06, 18, 'z', -0.36, 0.90, -0.34), {
      color: hexToRgb('#303540'), metallic: 0.25, roughness: 0.45
    });
    add('emniyet_kemeri_ic', makeBox(0.05, 0.46, 0.04, -0.68, 0.84, 0.18), {
      color: redAccent, metallic: 0.1, roughness: 0.65
    });
    add('el_freni_kolu', makeBox(0.06, 0.14, 0.28, 0.0, 0.60, 0.02), {
      color: darkMetal, metallic: 0.45, roughness: 0.4
    });

    finalizeLoadedMeshes();
    if (window.EhliyetimBridge && window.EhliyetimBridge.onModelLoaded) {
      window.EhliyetimBridge.onModelLoaded('procedural');
    }
  }

  // --- Full Offline glTF 2.0 / Binary .GLB Parser ---
  function computeFlatNormals(pos, idx) {
    const norm = new Float32Array(pos.length);
    for (let i = 0; i < idx.length; i += 3) {
      const i0 = idx[i] * 3, i1 = idx[i + 1] * 3, i2 = idx[i + 2] * 3;
      const a = [pos[i0], pos[i0 + 1], pos[i0 + 2]];
      const b = [pos[i1], pos[i1 + 1], pos[i1 + 2]];
      const c = [pos[i2], pos[i2 + 1], pos[i2 + 2]];
      const n = V3.norm(V3.cross(V3.sub(b, a), V3.sub(c, a)));
      for (const k of [i0, i1, i2]) {
        norm[k] += n[0]; norm[k + 1] += n[1]; norm[k + 2] += n[2];
      }
    }
    for (let i = 0; i < norm.length; i += 3) {
      const l = Math.hypot(norm[i], norm[i + 1], norm[i + 2]) || 1;
      norm[i] /= l; norm[i + 1] /= l; norm[i + 2] /= l;
    }
    return norm;
  }

  function readAccessor(gltf, binBuffer, accIdx) {
    const acc = gltf.accessors[accIdx];
    const bv = gltf.bufferViews[acc.bufferView];
    const compCounts = { SCALAR: 1, VEC2: 2, VEC3: 3, VEC4: 4, MAT4: 16 };
    const nComp = compCounts[acc.type] || 1;
    const byteOffset = (bv.byteOffset || 0) + (acc.byteOffset || 0);
    const stride = bv.byteStride || 0;
    const count = acc.count;
    const dv = new DataView(binBuffer, byteOffset);
    const compSizes = { 5120: 1, 5121: 1, 5122: 2, 5123: 2, 5125: 4, 5126: 4 };
    const cSize = compSizes[acc.componentType] || 4;
    const effStride = stride || (nComp * cSize);

    const out = acc.componentType === 5126 ? new Float32Array(count * nComp)
      : (acc.componentType === 5125 ? new Uint32Array(count * nComp) : new Uint16Array(count * nComp));

    for (let i = 0; i < count; i++) {
      const row = i * effStride;
      for (let c = 0; c < nComp; c++) {
        const off = row + c * cSize;
        let val = 0;
        if (acc.componentType === 5126) val = dv.getFloat32(off, true);
        else if (acc.componentType === 5125) val = dv.getUint32(off, true);
        else if (acc.componentType === 5123) val = dv.getUint16(off, true);
        else if (acc.componentType === 5122) val = dv.getInt16(off, true);
        else if (acc.componentType === 5121) val = dv.getUint8(off);
        else if (acc.componentType === 5120) val = dv.getInt8(off);
        out[i * nComp + c] = val;
      }
    }
    return out;
  }

  async function loadGlbModel(url) {
    try {
      const res = await fetch(url);
      if (!res.ok) throw new Error('HTTP ' + res.status);
      const buf = await res.arrayBuffer();
      const dv = new DataView(buf);
      let gltf = null;
      let binChunk = null;

      // Detect binary GLB magic 'glTF' (0x46546C67)
      if (buf.byteLength >= 12 && dv.getUint32(0, true) === 0x46546C67) {
        let offset = 12;
        while (offset + 8 <= buf.byteLength) {
          const chunkLen = dv.getUint32(offset, true);
          const chunkType = dv.getUint32(offset + 4, true);
          offset += 8;
          if (chunkType === 0x4E4F534A) { // JSON
            const jsonText = new TextDecoder('utf-8').decode(new Uint8Array(buf, offset, chunkLen));
            gltf = JSON.parse(jsonText);
          } else if (chunkType === 0x004E4942) { // BIN
            binChunk = buf.slice(offset, offset + chunkLen);
          }
          offset += chunkLen;
        }
      } else {
        // Plain .gltf JSON (supports embedded base64 data URI buffer)
        const text = new TextDecoder('utf-8').decode(new Uint8Array(buf));
        gltf = JSON.parse(text);
        if (gltf.buffers && gltf.buffers[0] && gltf.buffers[0].uri && gltf.buffers[0].uri.startsWith('data:')) {
          const b64 = gltf.buffers[0].uri.split(',')[1];
          const raw = atob(b64);
          const arr = new Uint8Array(raw.length);
          for (let i = 0; i < raw.length; i++) arr[i] = raw.charCodeAt(i);
          binChunk = arr.buffer;
        }
      }

      if (!gltf || !gltf.meshes || !binChunk) {
        throw new Error('Modelde geçerli geometri veya ikili tampon bulunamadı.');
      }

      // Traverse scene graph to collect world transforms per node
      const nodes = gltf.nodes || [];
      const extracted = [];

      function nodeLocalMatrix(n) {
        if (n.matrix) return new Float32Array(n.matrix);
        const t = n.translation ? M4.translate(n.translation[0], n.translation[1], n.translation[2]) : M4.identity();
        const r = n.rotation ? M4.fromQuat(n.rotation) : M4.identity();
        const s = n.scale ? M4.scale(n.scale[0], n.scale[1], n.scale[2]) : M4.identity();
        return M4.mul(M4.mul(t, r), s);
      }

      function visitNode(nodeIdx, parentMat) {
        const n = nodes[nodeIdx];
        if (!n) return;
        const worldMat = M4.mul(parentMat, nodeLocalMatrix(n));
        if (n.mesh !== undefined) {
          const mesh = gltf.meshes[n.mesh];
          const baseName = (n.name || mesh.name || ('Parca_' + nodeIdx)).trim();
          mesh.primitives.forEach((prim, pIdx) => {
            if (prim.attributes.POSITION === undefined) return;
            const rawPos = readAccessor(gltf, binChunk, prim.attributes.POSITION);
            let rawIdx;
            if (prim.indices !== undefined) {
              rawIdx = readAccessor(gltf, binChunk, prim.indices);
            } else {
              const vc = rawPos.length / 3;
              rawIdx = vc > 65535 ? new Uint32Array(vc) : new Uint16Array(vc);
              for (let i = 0; i < vc; i++) rawIdx[i] = i;
            }
            const worldPos = new Float32Array(rawPos.length);
            for (let i = 0; i < rawPos.length; i += 3) {
              const tp = M4.transformPoint(worldMat, [rawPos[i], rawPos[i + 1], rawPos[i + 2]]);
              worldPos[i] = tp[0]; worldPos[i + 1] = tp[1]; worldPos[i + 2] = tp[2];
            }
            const norms = computeFlatNormals(worldPos, rawIdx);
            const mat = (prim.material !== undefined && gltf.materials) ? gltf.materials[prim.material] : null;
            const pbr = mat && mat.pbrMetallicRoughness ? mat.pbrMetallicRoughness : {};
            const col = pbr.baseColorFactor ? [pbr.baseColorFactor[0], pbr.baseColorFactor[1], pbr.baseColorFactor[2]] : [0.72, 0.76, 0.84];
            const alpha = pbr.baseColorFactor && pbr.baseColorFactor[3] !== undefined ? pbr.baseColorFactor[3] : 1.0;
            const meshLabel = mesh.primitives.length > 1 ? `${baseName}_${pIdx + 1}` : baseName;
            extracted.push({
              name: meshLabel,
              positions: worldPos,
              normals: norms,
              indices: rawIdx,
              color: col,
              metallic: pbr.metallicFactor !== undefined ? pbr.metallicFactor : 0.4,
              roughness: pbr.roughnessFactor !== undefined ? pbr.roughnessFactor : 0.45,
              alpha
            });
          });
        }
        if (n.children) {
          for (const c of n.children) visitNode(c, worldMat);
        }
      }

      const sceneObj = (gltf.scenes && gltf.scenes[gltf.scene || 0]) || null;
      const roots = sceneObj && sceneObj.nodes ? sceneObj.nodes : nodes.map((_, i) => i);
      for (const r of roots) visitNode(r, M4.identity());

      if (extracted.length === 0) throw new Error('Modelde çizilebilir mesh bulunamadı.');

      // Auto-center & ground on y = 0 using Box3
      let minX = Infinity, minY = Infinity, minZ = Infinity;
      let maxX = -Infinity, maxY = -Infinity, maxZ = -Infinity;
      for (const e of extracted) {
        const p = e.positions;
        for (let i = 0; i < p.length; i += 3) {
          if (p[i] < minX) minX = p[i]; if (p[i] > maxX) maxX = p[i];
          if (p[i+1] < minY) minY = p[i+1]; if (p[i+1] > maxY) maxY = p[i+1];
          if (p[i+2] < minZ) minZ = p[i+2]; if (p[i+2] > maxZ) maxZ = p[i+2];
        }
      }
      const sizeX = maxX - minX, sizeY = maxY - minY, sizeZ = maxZ - minZ;
      const maxDim = Math.max(sizeX, sizeY, sizeZ, 0.001);
      const normScale = 4.4 / maxDim;
      const cx = (minX + maxX) / 2;
      const cz = (minZ + maxZ) / 2;

      disposeScene();
      const nameCounter = {};
      for (const e of extracted) {
        const p = e.positions;
        for (let i = 0; i < p.length; i += 3) {
          p[i] = (p[i] - cx) * normScale;
          p[i + 1] = (p[i + 1] - minY) * normScale;
          p[i + 2] = (p[i + 2] - cz) * normScale;
        }
        nameCounter[e.name] = (nameCounter[e.name] || 0) + 1;
        const uniqueName = nameCounter[e.name] > 1 ? `${e.name}_${nameCounter[e.name]}` : e.name;
        const lower = uniqueName.toLowerCase();
        const looksExterior = /body|kaporta|shell|hood|kaput|door|kapi|roof|tavan|fender|bumper|tampon|trunk|bagaj|paint|exterior/.test(lower);
        sceneMeshes.push(createGpuMesh(uniqueName, e, {
          color: e.color,
          metallic: e.metallic,
          roughness: e.roughness,
          alpha: e.alpha,
          isExterior: looksExterior
        }));
      }

      finalizeLoadedMeshes();
      animateCameraTo('front_iso');
      if (window.EhliyetimBridge && window.EhliyetimBridge.onModelLoaded) {
        window.EhliyetimBridge.onModelLoaded(url);
      }
    } catch (err) {
      console.error('GLB load failed:', err);
      buildProceduralCar();
      if (window.EhliyetimBridge && window.EhliyetimBridge.onModelError) {
        window.EhliyetimBridge.onModelError(String(err.message || err));
      }
    }
  }

  // --- Smooth 800ms Camera Presets ---
  const PRESETS = {
    front_iso: { azimuth: 0.68, polar: 1.18, distance: 5.4, target: [0, 0.72, 0] },
    front:     { azimuth: 0.0,  polar: 1.32, distance: 4.8, target: [0, 0.68, -0.3] },
    back:      { azimuth: Math.PI, polar: 1.30, distance: 4.9, target: [0, 0.72, 0.2] },
    side:      { azimuth: Math.PI / 2, polar: 1.36, distance: 5.2, target: [0, 0.68, 0] },
    top:       { azimuth: 0.02, polar: 0.14, distance: 6.2, target: [0, 0.6, 0] },
    engine:    { azimuth: 0.42, polar: 0.72, distance: 2.65, target: [0, 0.66, -1.32] }
  };

  function animateCameraTo(presetOrTarget, customTarget = null) {
    const dest = typeof presetOrTarget === 'string'
      ? (PRESETS[presetOrTarget] || PRESETS.front_iso)
      : presetOrTarget;
    cam.autoRotate = false;
    cam.anim = {
      startMs: performance.now(),
      durMs: 800,
      from: {
        azimuth: cam.azimuth,
        polar: cam.polar,
        distance: cam.distance,
        target: [...cam.target]
      },
      to: {
        azimuth: dest.azimuth !== undefined ? dest.azimuth : cam.azimuth,
        polar: dest.polar !== undefined ? dest.polar : cam.polar,
        distance: dest.distance !== undefined ? dest.distance : cam.distance,
        target: customTarget || dest.target || [...cam.target]
      }
    };
  }

  function focusOnMesh(meshName) {
    const m = sceneMeshes.find(x => x.name === meshName);
    if (!m) return;
    const worldCenter = M4.transformPoint(m.worldMatrix, m.center);
    const dist = Math.max(2.1, Math.min(4.0, m.radius * 4.2 + 1.6));
    animateCameraTo({
      azimuth: cam.azimuth,
      polar: Math.min(cam.polar, 1.15),
      distance: dist,
      target: worldCenter
    });
  }

  // --- Touch & Pointer OrbitControls + Tap Raycasting ---
  const pointers = new Map();
  let lastSingle = null;
  let lastPinchDist = null;
  let lastMid = null;
  let downTime = 0;
  let downPos = null;
  let totalDrag = 0;

  canvas.addEventListener('pointerdown', (e) => {
    canvas.setPointerCapture(e.pointerId);
    pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
    cam.autoRotate = false;
    cam.anim = null;
    if (pointers.size === 1) {
      lastSingle = { x: e.clientX, y: e.clientY };
      downPos = { x: e.clientX, y: e.clientY };
      downTime = performance.now();
      totalDrag = 0;
    } else if (pointers.size === 2) {
      const pts = Array.from(pointers.values());
      lastPinchDist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      lastMid = { x: (pts[0].x + pts[1].x) / 2, y: (pts[0].y + pts[1].y) / 2 };
    }
  });

  canvas.addEventListener('pointermove', (e) => {
    if (!pointers.has(e.pointerId)) return;
    pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
    if (pointers.size === 1 && lastSingle) {
      const dx = e.clientX - lastSingle.x;
      const dy = e.clientY - lastSingle.y;
      totalDrag += Math.hypot(dx, dy);
      cam.azimuth -= dx * 0.0085;
      cam.polar = Math.max(0.08, Math.min(Math.PI / 2 - 0.04, cam.polar - dy * 0.0075));
      lastSingle = { x: e.clientX, y: e.clientY };
    } else if (pointers.size === 2) {
      const pts = Array.from(pointers.values());
      const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      const mid = { x: (pts[0].x + pts[1].x) / 2, y: (pts[0].y + pts[1].y) / 2 };
      if (lastPinchDist && dist > 10) {
        cam.distance = Math.max(1.6, Math.min(11.5, cam.distance * (lastPinchDist / dist)));
      }
      if (lastMid) {
        const panScale = cam.distance * 0.0016;
        const dx = mid.x - lastMid.x;
        const dy = mid.y - lastMid.y;
        const right = [Math.cos(cam.azimuth), 0, -Math.sin(cam.azimuth)];
        cam.target[0] -= right[0] * dx * panScale;
        cam.target[2] -= right[2] * dx * panScale;
        cam.target[1] = Math.max(0.15, Math.min(2.6, cam.target[1] + dy * panScale));
      }
      lastPinchDist = dist;
      lastMid = mid;
      totalDrag += 20;
    }
  });

  function endPointer(e) {
    const wasSingleTap = pointers.size === 1 && downPos && totalDrag < 12 && (performance.now() - downTime) < 340;
    pointers.delete(e.pointerId);
    if (pointers.size < 2) { lastPinchDist = null; lastMid = null; }
    if (pointers.size === 0) { lastSingle = null; }
    if (wasSingleTap) {
      performRaycast(e.clientX, e.clientY);
    }
  }
  canvas.addEventListener('pointerup', endPointer);
  canvas.addEventListener('pointercancel', endPointer);

  // Mouse wheel support for desktop/emulator
  canvas.addEventListener('wheel', (e) => {
    e.preventDefault();
    cam.autoRotate = false;
    cam.distance = Math.max(1.6, Math.min(11.5, cam.distance * (1 + e.deltaY * 0.001)));
  }, { passive: false });

  // --- Exact Ray-Triangle Intersection ---
  let lastViewProj = M4.identity();
  let lastEye = [0, 2, 5];

  function rayTriIntersect(orig, dir, v0, v1, v2) {
    const EPS = 1e-6;
    const e1 = V3.sub(v1, v0);
    const e2 = V3.sub(v2, v0);
    const h = V3.cross(dir, e2);
    const a = V3.dot(e1, h);
    if (a > -EPS && a < EPS) return -1;
    const f = 1.0 / a;
    const s = V3.sub(orig, v0);
    const u = f * V3.dot(s, h);
    if (u < 0 || u > 1) return -1;
    const q = V3.cross(s, e1);
    const v = f * V3.dot(dir, q);
    if (v < 0 || u + v > 1) return -1;
    const t = f * V3.dot(e2, q);
    return t > EPS ? t : -1;
  }

  function performRaycast(clientX, clientY) {
    const rect = canvas.getBoundingClientRect();
    const ndcX = ((clientX - rect.left) / rect.width) * 2 - 1;
    const ndcY = 1 - ((clientY - rect.top) / rect.height) * 2;
    const invVP = M4.invert(lastViewProj);
    const nearPt = M4.transformPoint(invVP, [ndcX, ndcY, -1]);
    const farPt = M4.transformPoint(invVP, [ndcX, ndcY, 1]);
    const rayDir = V3.norm(V3.sub(farPt, nearPt));

    let bestT = Infinity;
    let bestName = '';

    for (const m of sceneMeshes) {
      if (!m.isSelectable) continue;
      // In X-ray mode, allow tapping right through translucent exterior body panels to pick internal parts
      if (xrayMode && m.isExterior) continue;

      const worldCenter = M4.transformPoint(m.worldMatrix, m.center);
      const oc = V3.sub(worldCenter, nearPt);
      const proj = V3.dot(oc, rayDir);
      if (proj < -m.radius) continue;
      const perpSq = V3.dot(oc, oc) - proj * proj;
      if (perpSq > (m.radius * 1.15) * (m.radius * 1.15)) continue;

      const invM = M4.invert(m.worldMatrix);
      const localOrig = M4.transformPoint(invM, nearPt);
      const localFar = M4.transformPoint(invM, farPt);
      const localDir = V3.norm(V3.sub(localFar, localOrig));

      const p = m.positions;
      const idx = m.indices;
      for (let i = 0; i < idx.length; i += 3) {
        const i0 = idx[i] * 3, i1 = idx[i + 1] * 3, i2 = idx[i + 2] * 3;
        const t = rayTriIntersect(
          localOrig, localDir,
          [p[i0], p[i0 + 1], p[i0 + 2]],
          [p[i1], p[i1 + 1], p[i1 + 2]],
          [p[i2], p[i2 + 1], p[i2 + 2]]
        );
        if (t > 0) {
          const hitLocal = V3.add(localOrig, V3.scale(localDir, t));
          const hitWorld = M4.transformPoint(m.worldMatrix, hitLocal);
          const worldDist = V3.len(V3.sub(hitWorld, nearPt));
          if (worldDist < bestT) {
            bestT = worldDist;
            bestName = m.name;
          }
        }
      }
    }

    if (window.EhliyetimBridge && window.EhliyetimBridge.onMeshTapped) {
      window.EhliyetimBridge.onMeshTapped(bestName);
    }
  }

  // --- Hinge Pivot Computation ---
  function getHingePivot(m, cfg) {
    const cx = (m.min[0] + m.max[0]) / 2;
    const cy = (m.min[1] + m.max[1]) / 2;
    const cz = (m.min[2] + m.max[2]) / 2;
    const hint = cfg.pivotHint || 'auto';
    if (hint === 'back') return [cx, m.max[1], m.max[2]];
    if (hint === 'front') return [cx, m.max[1], m.min[2]];
    if (hint === 'front_left') return [m.min[0], cy, m.min[2]];
    if (hint === 'front_right') return [m.max[0], cy, m.min[2]];
    if (cfg.axis === 'y') return [cx < 0 ? m.min[0] : m.max[0], cy, m.min[2]];
    return [cx, m.max[1], cz < 0 ? m.max[2] : m.min[2]];
  }

  // --- Main Render Loop (60 FPS target, DPR clamped [1, 2]) ---
  let lastTime = performance.now();
  function resize() {
    const dpr = Math.min(Math.max(window.devicePixelRatio || 1, 1), 2);
    const w = Math.floor(canvas.clientWidth * dpr);
    const h = Math.floor(canvas.clientHeight * dpr);
    if (canvas.width !== w || canvas.height !== h) {
      canvas.width = w;
      canvas.height = h;
    }
  }

  function render(now) {
    const dt = Math.min((now - lastTime) / 1000, 0.05);
    lastTime = now;
    resize();

    // Update camera animation (800ms smooth cubic ease-out)
    if (cam.anim) {
      const tRaw = Math.min(1, (now - cam.anim.startMs) / cam.anim.durMs);
      const t = 1 - Math.pow(1 - tRaw, 3);
      cam.azimuth = cam.anim.from.azimuth + (cam.anim.to.azimuth - cam.anim.from.azimuth) * t;
      cam.polar = cam.anim.from.polar + (cam.anim.to.polar - cam.anim.from.polar) * t;
      cam.distance = cam.anim.from.distance + (cam.anim.to.distance - cam.anim.from.distance) * t;
      cam.target[0] = cam.anim.from.target[0] + (cam.anim.to.target[0] - cam.anim.from.target[0]) * t;
      cam.target[1] = cam.anim.from.target[1] + (cam.anim.to.target[1] - cam.anim.from.target[1]) * t;
      cam.target[2] = cam.anim.from.target[2] + (cam.anim.to.target[2] - cam.anim.from.target[2]) * t;
      if (tRaw >= 1) cam.anim = null;
    } else if (cam.autoRotate) {
      cam.azimuth += dt * 0.22;
    }

    // Smoothly damp explode factor
    currentExplode += (targetExplode - currentExplode) * Math.min(1, dt * 8.0);

    // Update spring hinge physics
    for (const meshName in hingeConfigs) {
      const cfg = hingeConfigs[meshName];
      const targetDeg = openHinges.has(meshName) ? (cfg.maxAngleDeg || 50) : 0;
      if (!hingePhysics[meshName]) hingePhysics[meshName] = { angle: 0, vel: 0 };
      const st = hingePhysics[meshName];
      const force = (targetDeg - st.angle) * 120.0;
      const damp = -st.vel * 14.0;
      st.vel += (force + damp) * dt;
      st.angle += st.vel * dt;
    }

    gl.viewport(0, 0, canvas.width, canvas.height);
    gl.clearColor(0, 0, 0, 0);
    gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);
    gl.enable(gl.DEPTH_TEST);
    gl.enable(gl.BLEND);
    gl.blendFunc(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA);

    const aspect = canvas.width / Math.max(1, canvas.height);
    const proj = M4.perspective((42 * Math.PI) / 180, aspect, 0.1, 60.0);
    lastEye = [
      cam.target[0] + cam.distance * Math.sin(cam.polar) * Math.sin(cam.azimuth),
      cam.target[1] + cam.distance * Math.cos(cam.polar),
      cam.target[2] + cam.distance * Math.sin(cam.polar) * Math.cos(cam.azimuth)
    ];
    const view = M4.lookAt(lastEye, cam.target, [0, 1, 0]);
    lastViewProj = M4.mul(proj, view);

    gl.useProgram(prog);
    gl.uniformMatrix4fv(loc.uViewProj, false, lastViewProj);
    gl.uniform3fv(loc.uCamPos, new Float32Array(lastEye));

    // 1. Draw Studio Floor
    drawMeshObj(floorMesh, M4.identity(), [0.08, 0.09, 0.12], [0, 0, 0], 1.0, true);

    // 2. Compute mesh transforms and split opaque vs translucent pass
    const pulse = 0.45 + 0.55 * (0.5 + 0.5 * Math.sin(now * 0.0065));
    const hasCatFilter = highlightedMeshes.size > 0;
    const opaque = [];
    const transparent = [];

    if (flashState && now > flashState.endsAt) flashState = null;

    for (const m of sceneMeshes) {
      let mat = M4.identity();

      // Hinge spring transform
      const hCfg = hingeConfigs[m.name];
      if (hCfg && hingePhysics[m.name] && Math.abs(hingePhysics[m.name].angle) > 0.05) {
        const rad = (hingePhysics[m.name].angle * Math.PI) / 180;
        const piv = getHingePivot(m, hCfg);
        const rot = hCfg.axis === 'y' ? M4.rotY(rad) : (hCfg.axis === 'z' ? M4.rotZ(rad) : M4.rotX(rad));
        mat = M4.mul(M4.translate(piv[0], piv[1], piv[2]), M4.mul(rot, M4.translate(-piv[0], -piv[1], -piv[2])));
      }

      // Radial explode offset
      if (currentExplode > 0.002) {
        const dist = (currentExplode / 100) * 1.45;
        mat = M4.mul(M4.translate(m.explodeDir[0] * dist, m.explodeDir[1] * dist, m.explodeDir[2] * dist), mat);
      }

      m.worldMatrix = mat;

      // Determine target opacity & emissive highlight
      let alpha = m.baseAlpha;
      let emissive = [...m.emissive];

      if (xrayMode && m.isExterior) {
        alpha = Math.min(alpha, 0.16);
      }

      if (selectedMeshName) {
        if (m.name === selectedMeshName) {
          alpha = 1.0;
          emissive = [0.04 * pulse, 0.52 * pulse, 1.0 * pulse]; // Apple Blue #0A84FF pulse
        } else {
          alpha = Math.min(alpha, 0.25);
        }
      } else if (hasCatFilter) {
        if (highlightedMeshes.has(m.name)) {
          alpha = 1.0;
          emissive = [0.04 * 0.55, 0.45 * 0.55, 0.9 * 0.55];
        } else {
          alpha = Math.min(alpha, 0.22);
        }
      }

      if (flashState && flashState.meshName === m.name) {
        alpha = 1.0;
        const fPulse = 0.65 + 0.35 * Math.sin(now * 0.018);
        emissive = [flashState.colorRgb[0] * fPulse, flashState.colorRgb[1] * fPulse, flashState.colorRgb[2] * fPulse];
      }

      m.currentAlpha += (alpha - m.currentAlpha) * Math.min(1, dt * 10);
      const drawItem = { m, mat, emissive, alpha: m.currentAlpha };
      if (m.currentAlpha < 0.96) transparent.push(drawItem);
      else opaque.push(drawItem);
    }

    gl.depthMask(true);
    for (const item of opaque) {
      drawMeshObj(item.m, item.mat, item.m.color, item.emissive, item.alpha, false);
    }

    // Back-to-front sort translucent meshes for clean X-ray & 25% dim rendering
    transparent.sort((a, b) => {
      const wa = M4.transformPoint(a.mat, a.m.center);
      const wb = M4.transformPoint(b.mat, b.m.center);
      const da = V3.len(V3.sub(wa, lastEye));
      const db = V3.len(V3.sub(wb, lastEye));
      return db - da;
    });

    gl.depthMask(false);
    for (const item of transparent) {
      drawMeshObj(item.m, item.mat, item.m.color, item.emissive, item.alpha, false);
    }
    gl.depthMask(true);

    requestAnimationFrame(render);
  }

  function drawMeshObj(m, modelMat, baseColor, emissive, alpha, isFloor) {
    gl.uniformMatrix4fv(loc.uModel, false, modelMat);
    gl.uniform3fv(loc.uBaseColor, new Float32Array(baseColor));
    gl.uniform3fv(loc.uEmissive, new Float32Array(emissive));
    gl.uniform1f(loc.uMetallic, m.metallic);
    gl.uniform1f(loc.uRoughness, m.roughness);
    gl.uniform1f(loc.uAlpha, alpha);
    gl.uniform1f(loc.uIsFloor, isFloor ? 1.0 : 0.0);

    gl.bindBuffer(gl.ARRAY_BUFFER, m.posBuf);
    gl.enableVertexAttribArray(loc.aPos);
    gl.vertexAttribPointer(loc.aPos, 3, gl.FLOAT, false, 0, 0);

    gl.bindBuffer(gl.ARRAY_BUFFER, m.normBuf);
    gl.enableVertexAttribArray(loc.aNorm);
    gl.vertexAttribPointer(loc.aNorm, 3, gl.FLOAT, false, 0, 0);

    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, m.idxBuf);
    gl.drawElements(gl.TRIANGLES, m.indexCount, m.indexType, 0);
  }

  // --- Public API called from Android Compose ---
  window.Ehliyetim3D = {
    loadProcedural: () => {
      buildProceduralCar();
      animateCameraTo('front_iso');
    },
    loadModelUrl: (url) => {
      loadGlbModel(url);
    },
    setCameraPreset: (preset) => {
      animateCameraTo(preset);
    },
    setSelectedMesh: (meshName) => {
      selectedMeshName = meshName || null;
      if (selectedMeshName) focusOnMesh(selectedMeshName);
    },
    setHighlightedMeshes: (jsonArray) => {
      try {
        highlightedMeshes = new Set(JSON.parse(jsonArray || '[]'));
      } catch (_) {
        highlightedMeshes = new Set();
      }
    },
    setExplode: (percent) => {
      targetExplode = Math.max(0, Math.min(100, Number(percent) || 0));
    },
    setXray: (enabled) => {
      xrayMode = !!enabled;
    },
    setHinges: (configsJson, openArrayJson) => {
      try { hingeConfigs = JSON.parse(configsJson || '{}'); } catch (_) { hingeConfigs = {}; }
      try { openHinges = new Set(JSON.parse(openArrayJson || '[]')); } catch (_) { openHinges = new Set(); }
    },
    flashMesh: (meshName, hexColor, durationMs) => {
      if (!meshName) return;
      flashState = {
        meshName,
        colorRgb: hexToRgb(hexColor || '#34C759'),
        endsAt: performance.now() + (Number(durationMs) || 1200)
      };
      focusOnMesh(meshName);
    },
    dispose: () => {
      disposeScene();
    }
  };

  // Boot immediately with the built-in procedural sedan
  buildProceduralCar();
  requestAnimationFrame(render);
})();
