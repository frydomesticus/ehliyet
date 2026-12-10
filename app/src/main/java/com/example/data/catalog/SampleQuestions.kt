package com.example.data.catalog

import com.example.data.model.Ders
import com.example.data.model.Soru

object SampleQuestions {

    val initialQuestions: List<Soru> = listOf(
        // İLK YARDIM (5)
        Soru(
            id = "sample_iy_1",
            ders = Ders.ILKYARDIM,
            metin = "Yetişkin bir kazazedede temel yaşam desteği (kalp masajı ve suni solunum) uygulanırken göğüs basısı / suni solunum oranı aşağıdakilerden hangisidir?",
            siklar = listOf("15 bası / 2 solunum", "30 bası / 2 solunum", "20 bası / 1 solunum", "30 bası / 5 solunum"),
            dogru = 1,
            aciklama = "Yetişkinlerde temel yaşam desteği oranı 30 göğüs basısı ve 2 kurtarıcı solunum şeklinde uygulanır. Göğüs kemiği 5 cm çökecek şekilde dakikada 100-120 bası yapılır."
        ),
        Soru(
            id = "sample_iy_2",
            ders = Ders.ILKYARDIM,
            metin = "Bilinci kapalı ancak solunumu ve nabzı normal olan, omurga travması şüphesi bulunmayan bir yaralıya hangi pozisyon verilmelidir?",
            siklar = listOf("Şok pozisyonu", "Yarı oturur pozisyon", "Koma (yan yatış) pozisyonu", "Sırtüstü düz yatış"),
            dogru = 2,
            aciklama = "Bilinci kapalı fakat solunumu olan yaralılarda dilin geriye kaçmasını ve kusmuk aspirasyonunu önlemek için koma (yan yatış) pozisyonu verilir."
        ),
        Soru(
            id = "sample_iy_3",
            ders = Ders.ILKYARDIM,
            metin = "Atardamar kanamalarının en belirgin özelliği aşağıdakilerden hangisidir?",
            siklar = listOf(
                "Koyu kırmızı renkte ve sızıntı şeklinde olması",
                "Açık kırmızı renkte, kalp atımlarıyla uyumlu fışkırır tarzda olması",
                "Kendiliğinden kısa sürede pıhtılaşarak durması",
                "Yalnızca kılcal damar uçlarında görülmesi"
            ),
            dogru = 1,
            aciklama = "Atardamarlar temiz (oksijenden zengin) kan taşıdığı için açık kırmızı renktedir ve kalp basıncıyla senkronize şekilde fışkırarak akar; en tehlikeli kanama türüdür."
        ),
        Soru(
            id = "sample_iy_4",
            ders = Ders.ILKYARDIM,
            metin = "Kazazedede şok belirtileri görüldüğünde bacakların yaklaşık 30 cm yukarı kaldırılmasının temel amacı nedir?",
            siklar = listOf(
                "Sindirim sistemini rahatlatmak",
                "Bacaklardaki kanın beyin ve hayati organlara gitmesini sağlamak",
                "Kırık oluşumunu engellemek",
                "Vücut ısısını hızla düşürmek"
            ),
            dogru = 1,
            aciklama = "Şok pozisyonunda ayaklar 30 cm yukarı kaldırılarak yerçekimi yardımıyla kanın beyin, kalp ve akciğer gibi yaşamsal organlara yönlenmesi sağlanır."
        ),
        Soru(
            id = "sample_iy_5",
            ders = Ders.ILKYARDIM,
            metin = "Tam tıkanıklık yaşayan ve nefes alamayan, konuşamayan, ellerini boğazına götüren bilinci açık bir kişiye hangi ilk yardım uygulaması yapılır?",
            siklar = listOf(
                "Su içirilir",
                "Sırtüstü yatırılıp kalp masajı yapılır",
                "Heimlich manevrası (karına bası) uygulanır",
                "Sadece öksürmeye teşvik edilir"
            ),
            dogru = 2,
            aciklama = "Tam tıkanma belirtisi gösteren bilinci açık kazazedede hava yolunu açmak için Heimlich manevrası (karına içe ve yukarı doğru bası) uygulanır."
        ),

        // TRAFİK VE ÇEVRE (5)
        Soru(
            id = "sample_tr_1",
            ders = Ders.TRAFIK,
            metin = "Saatte 90 km hızla seyreden bir otomobil sürücüsü, normal hava ve yol koşullarında önündeki aracı en az kaç metre mesafeden takip etmelidir?",
            siklar = listOf("30 metre", "45 metre", "60 metre", "90 metre"),
            dogru = 1,
            aciklama = "Takip mesafesi, aracın km/saat cinsinden hızının en az yarısı kadar metredir (90 / 2 = 45 metre) veya 2 saniyede kat edilen yol uzunluğudur."
        ),
        Soru(
            id = "sample_tr_2",
            ders = Ders.TRAFIK,
            metin = "Kontrolsüz bir kavşakta karşılaşan sürücülerden aksine bir işaret yoksa geçiş önceliği kuralı aşağıdakilerden hangisidir?",
            siklar = listOf(
                "Soldan gelen araca yol verilir",
                "Sağdan gelen araca yol verilir",
                "Hızı daha yüksek olan araç önce geçer",
                "Büyük araç küçük araca göre önceliklidir"
            ),
            dogru = 1,
            aciklama = "Kontrolsüz kavşaklarda bütün sürücüler, aynı şartlardaki kavşakta kendi sağından gelen araca ilk geçiş hakkını vermek zorundadır."
        ),
        Soru(
            id = "sample_tr_3",
            ders = Ders.TRAFIK,
            metin = "Yerleşim yerleri dışındaki bölünmüş karayollarında otomobiller (M1) için yasal azami hız sınırı kaç km/saattir?",
            siklar = listOf("90 km/saat", "100 km/saat", "110 km/saat", "120 km/saat"),
            dogru = 2,
            aciklama = "Otomobiller için hız sınırları: yerleşim yeri içi 50, şehirlerarası çift yönlü yol 90, bölünmüş yol 110, otoyol 130/140 km/saattir."
        ),
        Soru(
            id = "sample_tr_4",
            ders = Ders.TRAFIK,
            metin = "Kırmızı ışıkla birlikte aynı anda yanan sarı ışık sürücüye neyi bildirir?",
            siklar = listOf(
                "Yolun kapanmak üzere olduğunu",
                "Yolun trafiğe açılmak üzere olduğunu, harekete hazırlanılması gerektiğini",
                "Yalnızca sağa dönüş yapılabileceğini",
                "Kavşağın arızalı olduğunu"
            ),
            dogru = 1,
            aciklama = "Kırmızı ışıkla birlikte yanan sarı ışık, hemen ardından yeşil ışığın yanacağını ve yolun trafiğe açılmak üzere olduğunu gösterir."
        ),
        Soru(
            id = "sample_tr_5",
            ders = Ders.TRAFIK,
            metin = "Aşağıdakilerden hangisi araçta yakıt tasarrufu ve çevre koruma açısından doğru bir sürüş alışkanlığıdır?",
            siklar = listOf(
                "Lastik hava basınçlarını fabrika değerinin altında tutmak",
                "Ani hızlanma ve sert frenlerden kaçınarak uygun viteste sabit hızda sürmek",
                "Aracı park halinde uzun süre rölantide çalıştırmak",
                "Hava filtresini bakım zamanı geçse de değiştirmemek"
            ),
            dogru = 1,
            aciklama = "Akıcı sürüş, doğru vites seçimi, fabrika değerinde lastik basıncı ve düzenli bakım hem yakıt tüketimini hem de egzoz emisyonlarını azaltır."
        ),

        // MOTOR VE ARAÇ TEKNİĞİ (5)
        Soru(
            id = "sample_mt_1",
            ders = Ders.MOTOR,
            metin = "Seyir halindeyken gösterge panelinde kırmızı yağ basıncı ikaz lambası yanarsa sürücü ne yapmalıdır?",
            siklar = listOf(
                "Hızını artırarak en yakın servise kadar sürmelidir",
                "Trafik kurallarına uyarak aracı derhal durdurup kontağı kapatmalıdır",
                "Sadece klimayı kapatıp yola devam etmelidir",
                "Radyatöre soğuk su eklemelidir"
            ),
            dogru = 1,
            aciklama = "Yağ lambasının yanması motorun yağlanmadığını gösterir. Sürmeye devam etmek motorun yatak sarmasına yol açar; araç hemen güvenle durdurulup motor kapatılmalıdır."
        ),
        Soru(
            id = "sample_mt_2",
            ders = Ders.MOTOR,
            metin = "Motor soğutma suyunun ideal çalışma sıcaklığında kalmasını sağlayan ve açılıp kapanarak su dolaşımını düzenleyen parça hangisidir?",
            siklar = listOf("Alternatör", "Termostat", "Katalitik konvertör", "Diferansiyel"),
            dogru = 1,
            aciklama = "Termostat, motor soğukken kapalı kalarak hızlı ısınmayı sağlar; motor çalışma sıcaklığına ulaştığında açılarak suyun radyatörden geçmesine izin verir."
        ),
        Soru(
            id = "sample_mt_3",
            ders = Ders.MOTOR,
            metin = "Virajlarda iç ve dış tekerleklerin farklı hızlarda dönmesini sağlayarak aracın savrulmadan dönmesine yardımcı olan güç aktarma organı hangisidir?",
            siklar = listOf("Şanzıman", "Debriyaj", "Diferansiyel", "Volan"),
            dogru = 2,
            aciklama = "Diferansiyel, şafttan aldığı dönme hareketini akslara iletirken viraj içindeki tekerleğin daha yavaş, dışındakinin daha hızlı dönmesini sağlar."
        ),
        Soru(
            id = "sample_mt_4",
            ders = Ders.MOTOR,
            metin = "Süspansiyon sisteminde helezon yayların yol bozukluklarından kaynaklanan salınım süresini kısaltan parça aşağıdakilerden hangisidir?",
            siklar = listOf("Amortisör", "Rotil", "Fren kaliperi", "Aks mili"),
            dogru = 0,
            aciklama = "Yaylar darbeyi emer ancak salınmaya devam eder; amortisör bu salınımları sönümleyerek tekerleklerin yol temasını ve konforu korur."
        ),
        Soru(
            id = "sample_mt_5",
            ders = Ders.MOTOR,
            metin = "Akü kutup başları sökülürken veya takılırken kısa devreyi önlemek için izlenmesi gereken doğru sıra nedir?",
            siklar = listOf(
                "Sökerken önce artı (+), takarken önce eksi (-)",
                "Sökerken önce eksi (-), takarken önce artı (+)",
                "Her iki kutup başı aynı anda sökülmelidir",
                "Sıralamanın elektrik sistemi açısından önemi yoktur"
            ),
            dogru = 1,
            aciklama = "Sökerken önce eksi (-) şase bağlantısı ayrılır ki anahtar gövdeye değerse kıvılcım/kısa devre oluşmasın; takarken önce artı (+) sonra eksi (-) bağlanır."
        ),

        // TRAFİK ADABI (5)
        Soru(
            id = "sample_ad_1",
            ders = Ders.ADAP,
            metin = "Trafikte diğer sürücülerin ve yayaların duygularını anlamaya çalışarak kendini onların yerine koyma becerisine ne ad verilir?",
            siklar = listOf("Öfke kontrolü", "Empati", "İhlal algısı", "Refleks tepki"),
            dogru = 1,
            aciklama = "Empati, trafikteki diğer bireylerin bakış açısını ve içinde bulundukları durumu anlayarak daha saygılı ve güvenli kararlar almamızı sağlar."
        ),
        Soru(
            id = "sample_ad_2",
            ders = Ders.ADAP,
            metin = "Yağmurlu bir havada yaya kaldırımı kenarında biriken su birikintisinden geçerken bir sürücünün hızını düşürmesi hangi trafik adabı değerini gösterir?",
            siklar = listOf("Diğergamlık ve saygı", "Hız tutkunluğu", "Bencillik", "Acelecilik"),
            dogru = 0,
            aciklama = "Yayalara su sıçratmamak için yavaşlamak, trafikte başkalarının haklarına saygı göstermenin ve diğergamlığın somut bir örneğidir."
        ),
        Soru(
            id = "sample_ad_3",
            ders = Ders.ADAP,
            metin = "Yoğun trafikte siren çalarak yaklaşan bir ambulansa fermuar sistemiyle yol açmak aşağıdakilerden hangisine doğrudan katkı sağlar?",
            siklar = listOf(
                "Yakıt tüketiminin artmasına",
                "Yaşama hakkının korunmasına ve acil müdahalenin gecikmemesine",
                "Sadece trafik cezalarından kaçınılmasına",
                "Kavşak yoğunluğunun artmasına"
            ),
            dogru = 1,
            aciklama = "Geçiş üstünlüğüne sahip acil yardım araçlarına fermuar yöntemiyle koridor açmak, insan hayatının kurtarılması için kritik öneme sahiptir."
        ),
        Soru(
            id = "sample_ad_4",
            ders = Ders.ADAP,
            metin = "Hatalı şerit değiştiren başka bir sürücüye korna çalıp el kol hareketi yaparak tartışmaya girmek yerine sakin kalmak hangi yetkinliğin göstergesidir?",
            siklar = listOf("Öfke yönetimi ve sabır", "Trafik kayıtsızlığı", "Kural ihlali", "Dikkat dağınıklığı"),
            dogru = 0,
            aciklama = "Trafikte öfke yönetimi, çatışmaları büyümeden önler ve hem kendi güvenliğimizi hem diğer yol kullanıcılarının güvenliğini korur."
        ),
        Soru(
            id = "sample_ad_5",
            ders = Ders.ADAP,
            metin = "Engelli sürücüler için ayrılmış park alanına engelli olmadığı halde aracını park eden bir sürücü trafik adabı açısından ne yapmış olur?",
            siklar = listOf(
                "Zaman tasarrufu sağlamış olur",
                "Başkasının erişim ve kullanım hakkını gasp etmiş olur",
                "Kısa süreliyse herhangi bir hak ihlali yapmamış olur",
                "Trafik akışını hızlandırmış olur"
            ),
            dogru = 1,
            aciklama = "Engelli park yerleri, hareket kısıtlılığı bulunan bireylerin toplumsal yaşama erişimi için ayrılmıştır; izinsiz park etmek hem yasal ihlal hem ciddi bir hak gaspıdır."
        )
    )
}
