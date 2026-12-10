package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.catalog.DefaultParts
import com.example.data.model.AracModeli
import com.example.ui.viewmodel.GarageUiState
import com.example.utils.JsonCodecs
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream

private class GarageJsBridge(
    private val onMeshes: (List<String>) -> Unit,
    private val onTap: (String?) -> Unit,
    private val onError: (String) -> Unit,
    private val onLoaded: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onMeshesLoaded(jsonArray: String) {
        val list = mutableListOf<String>()
        runCatching {
            val arr = JSONArray(jsonArray)
            for (i in 0 until arr.length()) {
                val item = arr.optString(i, "")
                if (item.isNotBlank()) list.add(item)
            }
        }
        mainHandler.post { onMeshes(list) }
    }

    @JavascriptInterface
    fun onMeshTapped(meshName: String?) {
        val clean = meshName?.takeIf { it.isNotBlank() }
        mainHandler.post { onTap(clean) }
    }

    @JavascriptInterface
    fun onModelError(message: String) {
        mainHandler.post { onError(message) }
    }

    @JavascriptInterface
    fun onModelLoaded(@Suppress("UNUSED_PARAMETER") src: String) {
        mainHandler.post { onLoaded() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Garage3DWebView(
    activeModel: AracModeli?,
    modelsDir: File,
    garageState: GarageUiState,
    onMeshesLoaded: (List<String>) -> Unit,
    onMeshTapped: (String?) -> Unit,
    onModelError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isPageReady by remember { mutableStateOf(false) }

    val latestOnMeshes by rememberUpdatedState(onMeshesLoaded)
    val latestOnTap by rememberUpdatedState(onMeshTapped)
    val latestOnError by rememberUpdatedState(onModelError)

    val bridge = remember {
        GarageJsBridge(
            onMeshes = { latestOnMeshes(it) },
            onTap = { latestOnTap(it) },
            onError = { latestOnError(it) },
            onLoaded = { isPageReady = true }
        )
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(Color.TRANSPARENT)
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = false
                    allowFileAccess = false
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }
                addJavascriptInterface(bridge, "EhliyetimBridge")
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val uri = request?.url ?: return null
                        if (uri.host != "ehliyetim.local") return null
                        val path = uri.path?.trimStart('/') ?: return null
                        return try {
                            when {
                                path == "index.html" -> WebResourceResponse(
                                    "text/html",
                                    "UTF-8",
                                    ctx.assets.open("garage3d/index.html")
                                )
                                path == "engine.js" -> WebResourceResponse(
                                    "application/javascript",
                                    "UTF-8",
                                    ctx.assets.open("garage3d/engine.js")
                                )
                                path.startsWith("models/") -> {
                                    val fileName = path.removePrefix("models/").substringBefore("?")
                                    val file = File(modelsDir, fileName)
                                    if (file.exists() && file.canonicalPath.startsWith(modelsDir.canonicalPath)) {
                                        val mime = if (fileName.endsWith(".gltf", true)) {
                                            "model/gltf+json"
                                        } else {
                                            "model/gltf-binary"
                                        }
                                        WebResourceResponse(mime, null, FileInputStream(file))
                                    } else {
                                        null
                                    }
                                }
                                else -> null
                            }
                        } catch (_: Throwable) {
                            null
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isPageReady = true
                    }
                }
                loadUrl("https://ehliyetim.local/index.html")
                webViewRef = this
            }
        }
    )

    // Sync active model
    LaunchedEffect(isPageReady, activeModel?.id, activeModel?.dosyaYolu) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady || activeModel == null) return@LaunchedEffect
        if (activeModel.isProceduralDefault) {
            wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.loadProcedural();", null)
        } else {
            val safeUrl = JSONObject.quote("https://ehliyetim.local/models/${activeModel.dosyaYolu}")
            wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.loadModelUrl($safeUrl);", null)
        }
    }

    // Sync camera preset
    LaunchedEffect(isPageReady, garageState.cameraTriggerCounter) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady || garageState.cameraTriggerCounter == 0) return@LaunchedEffect
        val preset = JSONObject.quote(garageState.activeCameraPreset)
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.setCameraPreset($preset);", null)
    }

    // Sync selected mesh
    LaunchedEffect(isPageReady, garageState.selectedMeshName) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady) return@LaunchedEffect
        val arg = garageState.selectedMeshName?.let { JSONObject.quote(it) } ?: "null"
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.setSelectedMesh($arg);", null)
    }

    // Sync category highlighted meshes
    LaunchedEffect(isPageReady, garageState.selectedCategoryFilter, activeModel?.parcaEslesmeleri) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady) return@LaunchedEffect
        val cat = garageState.selectedCategoryFilter
        val highlighted = if (cat == null || activeModel == null) {
            emptyList()
        } else {
            activeModel.parcaEslesmeleri.entries
                .filter { (_, partId) -> DefaultParts.byId[partId]?.kategori == cat }
                .map { it.key }
        }
        val json = JSONObject.quote(JSONArray(highlighted).toString())
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.setHighlightedMeshes($json);", null)
    }

    // Sync explode factor
    LaunchedEffect(isPageReady, garageState.explodePercent) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady) return@LaunchedEffect
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.setExplode(${garageState.explodePercent});", null)
    }

    // Sync X-ray mode
    LaunchedEffect(isPageReady, garageState.isXrayMode) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady) return@LaunchedEffect
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.setXray(${garageState.isXrayMode});", null)
    }

    // Sync hinges & open state
    LaunchedEffect(isPageReady, activeModel?.menteseAyarlari, garageState.openHingeMeshes) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!isPageReady || activeModel == null) return@LaunchedEffect
        val cfgJson = JSONObject.quote(JsonCodecs.encodeHingeMap(activeModel.menteseAyarlari))
        val openJson = JSONObject.quote(JSONArray(garageState.openHingeMeshes.toList()).toString())
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.setHinges($cfgJson, $openJson);", null)
    }

    // Sync quiz flash events
    LaunchedEffect(isPageReady, garageState.sceneFlashEvent?.id) {
        val wv = webViewRef ?: return@LaunchedEffect
        val ev = garageState.sceneFlashEvent ?: return@LaunchedEffect
        if (!isPageReady) return@LaunchedEffect
        val m = JSONObject.quote(ev.meshName)
        val c = JSONObject.quote(ev.colorHex)
        wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.flashMesh($m, $c, ${ev.durationMs});", null)
    }

    // Dispose GPU resources & WebView cleanly when leaving Garage
    DisposableEffect(context) {
        onDispose {
            webViewRef?.let { wv ->
                wv.evaluateJavascript("window.Ehliyetim3D && window.Ehliyetim3D.dispose();", null)
                wv.removeJavascriptInterface("EhliyetimBridge")
                wv.destroy()
            }
            webViewRef = null
        }
    }
}
