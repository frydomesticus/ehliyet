package com.example.data.catalog

import com.example.data.model.HingeConfig
import com.example.data.model.Parca
import com.example.data.model.ParcaKategori

object DefaultParts {

    val all: List<Parca> = listOf(
        // MOTOR
        Parca(
            id = "motor_blogu",
            ad = "Motor bloğu",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Silindirlerin, krank milinin ve soğutma kanallarının yer aldığı motorun ana gövdesidir.",
            sinavNotu = "Sınavda motorun ana iskeletini oluşturan ve hareketli parçalara yataklık eden temel parça olarak sorulur."
        ),
        Parca(
            id = "silindir_kapagi",
            ad = "Silindir kapağı",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Motor bloğunun üstünü kapatır; yanma odalarını, subapları ve buji/enjektör yuvalarını barındırır.",
            sinavNotu = "Contasının yanması durumunda motor yağının suya veya suyun yağa karışması belirtisi sıkça sorulur."
        ),
        Parca(
            id = "buji",
            ad = "Buji",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Benzinli ve LPG'li motorlarda sıkıştırılmış yakıt-hava karışımını kıvılcımla ateşleyen parçadır.",
            sinavNotu = "Sadece benzinli/LPG'li (kıvılcım ateşlemeli) motorlarda bulunur; dizel motorlarda bunun yerine kızdırma bujisi ve enjektör vardır."
        ),
        Parca(
            id = "radyator",
            ad = "Radyatör",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Motordan ısınarak gelen soğutma suyunu peteklerinden geçen hava akımıyla soğutan ısı değiştiricidir.",
            sinavNotu = "Soğutma suyu peteklerin üzerinde olmalıdır; tıkanması veya su eksikliği hararet sebebidir."
        ),
        Parca(
            id = "radyator_fani",
            ad = "Radyatör fanı",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Özellikle araç düşük hızda veya dururken radyatör peteklerinden hava çekerek soğutmayı hızlandırır.",
            sinavNotu = "Fan müşürü arızalanırsa fan devreye girmez ve araç yoğun trafikte hararet yapar."
        ),
        Parca(
            id = "termostat",
            ad = "Termostat",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Soğutma suyunun dolaşımını kontrol ederek motorun ideal çalışma sıcaklığında (yaklaşık 90°C) kalmasını sağlar.",
            sinavNotu = "Kapalı kalırsa motor hararet yapar; çıkarılırsa motor geç ısınır, yakıt tüketimi ve aşınma artar."
        ),
        Parca(
            id = "su_pompasi",
            ad = "Su pompası",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Devirdaim pompası olarak da bilinir; soğutma suyunu motor bloğu ile radyatör arasında sürekli dolaştırır.",
            sinavNotu = "V kayışının kopması durumunda su pompası çalışmaz ve motor hızla hararet yapar."
        ),
        Parca(
            id = "yag_cubugu",
            ad = "Yağ çubuğu",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Karterdeki motor yağının seviyesini ve görsel durumunu kontrol etmek için kullanılan ölçü çubuğudur.",
            sinavNotu = "Yağ seviyesi araç düz zemindeyken ve motor durdurulduktan birkaç dakika sonra iki çizgi arasında olmalıdır."
        ),
        Parca(
            id = "yag_karteri",
            ad = "Yağ karteri",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Motor bloğunun alt kısmında bulunan ve motor yağına depoluk eden muhafaza haznesidir.",
            sinavNotu = "Sınavda 'motor yağına depoluk eden parça hangisidir?' sorusunun doğrudan cevabıdır."
        ),
        Parca(
            id = "hava_filtresi",
            ad = "Hava filtresi",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Motora emilen havadaki toz, polen ve yabancı maddeleri süzerek silindirlere temiz hava ulaşmasını sağlar.",
            sinavNotu = "Tıkanırsa motor zengin karışımla çalışır, çekiş düşer, egzozdan siyah duman çıkar ve yakıt tüketimi artar."
        ),
        Parca(
            id = "yakit_deposu",
            ad = "Yakıt deposu",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Aracın çalışması için gerekli yakıtı güvenli biçimde depolayan tanktır.",
            sinavNotu = "Yakıt göstergesi ikaz lambası yandığında en yakın istasyondan yakıt alınması gerektiği ve kapağın sızdırmazlığı sorulur."
        ),
        Parca(
            id = "enjektor",
            ad = "Enjektör",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Yakıtı yüksek basınç altında ince zerrecikler halinde yanma odasına veya emme manifolduna püskürten elemandır.",
            sinavNotu = "Dizel motorlarda sıkıştırılmış sıcak hava üzerine motorini püskürterek yanmayı başlatır."
        ),
        Parca(
            id = "egzoz_manifoldu",
            ad = "Egzoz manifoldu",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Silindirlerde yanma sonrası oluşan sıcak egzoz gazlarını toplayıp egzoz borusuna yönlendirir.",
            sinavNotu = "Egzoz sisteminde gazların motordan çıktığı ilk bağlantı noktasıdır; çatlağı gürültü ve gaz kaçağı yapar."
        ),
        Parca(
            id = "katalitik_konvertor",
            ad = "Katalitik konvertör",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Egzoz gazlarındaki karbonmonoksit ve azot oksit gibi zararlı maddeleri kimyasal tepkimeyle zararsız hale getirir.",
            sinavNotu = "Çevre kirliliğini azaltan parça olarak sorulur; aracın egzoz sisteminden kesinlikle çıkarılmamalıdır."
        ),
        Parca(
            id = "susturucu",
            ad = "Susturucu",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Egzoz gazlarının dışarı çıkarken oluşturduğu basınç dalgalarını sönümleyerek gürültü kirliliğini azaltır.",
            sinavNotu = "Egzoz susturucusunun sökülmesi veya delinmesi gürültü kirliliği yaratır ve trafik kurallarına aykırıdır."
        ),
        Parca(
            id = "sanziman",
            ad = "Şanzıman",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Vites kutusudur; motorun ürettiği torku ve devri yol ile hız koşullarına göre tekerleklere aktarır.",
            sinavNotu = "Güç aktarma organları sıralamasında debriyajdan hemen sonra gelir; araca geri hareket yeteneği de kazandırır."
        ),
        Parca(
            id = "debriyaj",
            ad = "Debriyaj",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Kavrama sistemidir; vites değiştirirken veya kalkışta motor ile şanzıman arasındaki hareket iletimini kesip birleştirir.",
            sinavNotu = "Sürüş sırasında ayağın sürekli debriyaj pedalında tutulması debriyaj balatasının erken aşınmasına yol açar."
        ),
        Parca(
            id = "kardan_mili",
            ad = "Kardan mili",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Şaft olarak da bilinir; arkadan itişli araçlarda şanzımandan aldığı dönme hareketini arka diferansiyele iletir.",
            sinavNotu = "Güç aktarma organlarında vites kutusu ile diferansiyel arasındaki bağlantıyı sağlayan mil olarak sorulur."
        ),
        Parca(
            id = "diferansiyel",
            ad = "Diferansiyel",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Şafttan gelen hareketi 90 derece çevirerek akslara iletir ve virajlarda iç-dış tekerleklerin farklı hızda dönmesini sağlar.",
            sinavNotu = "'Virajlarda tekerleklerin farklı hızlarda dönmesini sağlayan güç aktarma organı' tanımıyla sıkça çıkar."
        ),
        Parca(
            id = "aks",
            ad = "Aks",
            kategori = ParcaKategori.MOTOR,
            aciklama = "Diferansiyelden aldığı dönme hareketini doğrudan tahrik tekerleklerine aktaran çelik millerdir.",
            sinavNotu = "Güç aktarma organlarının son halkasıdır: Motor -> Debriyaj -> Şanzıman -> Şaft -> Diferansiyel -> Aks -> Tekerlek."
        ),

        // ELEKTRİK
        Parca(
            id = "aku",
            ad = "Akü",
            kategori = ParcaKategori.ELEKTRIK,
            aciklama = "Kimyasal enerjiyi elektrik enerjisine dönüştürerek marş motoruna ilk hareket gücünü ve kapalıyken alıcılara enerji sağlar.",
            sinavNotu = "Kutup başı sökülürken önce eksi (-), takılırken önce artı (+) bağlanır; elektrolit seviyesi plakaların 1 cm üstünde olmalıdır."
        ),
        Parca(
            id = "alternator",
            ad = "Alternatör",
            kategori = ParcaKategori.ELEKTRIK,
            aciklama = "Şarj dinamosudur; motor çalışırken mekanik enerjiyi elektrik enerjisine çevirerek aküyü şarj eder ve alıcıları besler.",
            sinavNotu = "Seyir halindeyken gösterge panelinde akü (şarj) ikaz ışığı yanarsa alternatör şarj etmiyor demektir; araç durdurulmalıdır."
        ),
        Parca(
            id = "mars_motoru",
            ad = "Marş motoru",
            kategori = ParcaKategori.ELEKTRIK,
            aciklama = "Aküden aldığı elektrik enerjisini mekanik enerjiye dönüştürerek volan dişlisi üzerinden motora ilk hareketi verir.",
            sinavNotu = "Marş yapma süresi 10-15 saniyeyi geçmemelidir; motor çalışırken tekrar marşa basılırsa marş dişlisi zarar görür."
        ),

        // FREN
        Parca(
            id = "fren_diski",
            ad = "Fren diski",
            kategori = ParcaKategori.FREN,
            aciklama = "Tekerlekle birlikte dönen metal disktir; balataların iki yandan sıkıştırmasıyla sürtünme oluşturarak aracı yavaşlatır.",
            sinavNotu = "Disk yüzeyinin yamulması frenleme sırasında direksiyonda ve pedalda titremeye sebep olur."
        ),
        Parca(
            id = "fren_balatasi",
            ad = "Fren balatası",
            kategori = ParcaKategori.FREN,
            aciklama = "Fren diskine veya kampanaya sürtünerek kinetik enerjiyi ısıya dönüştüren yüksek sürtünmeli aşınma elemanıdır.",
            sinavNotu = "Balatalar aşındığında fren mesafesi uzar, metal sürtme sesi gelir ve gösterge panelinde balata uyarısı yanabilir."
        ),
        Parca(
            id = "kaliper",
            ad = "Kaliper",
            kategori = ParcaKategori.FREN,
            aciklama = "Fren hidroliği basıncıyla pistonlarını hareket ettirerek fren balatalarını fren diskine bastıran kıskaç mekanizmasıdır.",
            sinavNotu = "Hidrolik fren sisteminde tekerlek düzeyinde mekanik sıkma kuvvetini üreten parçadır."
        ),
        Parca(
            id = "fren_hidroligi_haznesi",
            ad = "Fren hidroliği haznesi",
            kategori = ParcaKategori.FREN,
            aciklama = "Fren pedalına basıldığında basıncı tekerleklere ileten hidrolik yağın depolandığı şeffaf kaptır.",
            sinavNotu = "Hidrolik seviyesi günlük/haftalık kontrol edilmelidir; eksilmesi veya sistemde hava olması frenlerin tutmamasına yol açar."
        ),
        Parca(
            id = "el_freni",
            ad = "El freni",
            kategori = ParcaKategori.FREN,
            aciklama = "Park halindeki aracın kaymasını önleyen, genellikle arka tekerlekleri mekanik veya elektronik olarak kilitleyen fren sistemidir.",
            sinavNotu = "Araç park edildiğinde mutlaka çekilmelidir; çekili unutulup sürülürse arka fren balataları aşırı ısınır ve yanar."
        ),

        // SÜSPANSİYON
        Parca(
            id = "amortisor",
            ad = "Amortisör",
            kategori = ParcaKategori.SUSPANSIYON,
            aciklama = "Helezon yayların yol bozukluklarından dolayı yaptığı salınımları sönümleyerek yol tutuşunu ve sürüş konforunu korur.",
            sinavNotu = "Sınavda 'yay salınım süresini kısaltan parça hangisidir?' sorusunun klasik cevabıdır."
        ),
        Parca(
            id = "helezon_yay",
            ad = "Helezon yay",
            kategori = ParcaKategori.SUSPANSIYON,
            aciklama = "Yoldan gelen darbe ve titreşimleri esneyerek emen, aracın ağırlığını taşıyan sarmal çelik yaydır.",
            sinavNotu = "Süspansiyon sisteminin darbe emici temel elemanıdır; amortisörle birlikte çalışır."
        ),
        Parca(
            id = "rotil",
            ad = "Rotil",
            kategori = ParcaKategori.SUSPANSIYON,
            aciklama = "Ön düzen ve salıncak bağlantılarında tekerleğin hem direksiyon hareketini hem dikey esnemesini sağlayan küresel mafsaldır.",
            sinavNotu = "Aşınmış rotil direksiyonda boşluk, ön takımdan ses gelmesi ve lastiklerin düzensiz aşınmasına neden olur."
        ),
        Parca(
            id = "direksiyon_kutusu",
            ad = "Direksiyon kutusu",
            kategori = ParcaKategori.SUSPANSIYON,
            aciklama = "Direksiyon simidinin dairesel hareketini doğrusal harekete çevirerek rot kolları aracılığıyla ön tekerleklere iletir.",
            sinavNotu = "Araca yön verilmesini sağlayan ön düzen sisteminin merkezidir; hidrolik yağ eksilirse direksiyon sertleşir."
        ),
        Parca(
            id = "lastik",
            ad = "Lastik",
            kategori = ParcaKategori.SUSPANSIYON,
            aciklama = "Aracın yolla temas eden tek noktasıdır; tutunma, frenleme, yönlendirme ve darbe emişini sağlar.",
            sinavNotu = "Yasal asgari diş derinliği 1,6 mm'dir; düşük basınç kenarlardan, yüksek basınç ortadan aşınmaya neden olur."
        ),
        Parca(
            id = "jant",
            ad = "Jant",
            kategori = ParcaKategori.SUSPANSIYON,
            aciklama = "Lastiğin üzerine oturtulduğu ve bijon somunlarıyla tekerlek poryasına bağlanan metal çemberdir.",
            sinavNotu = "Balans ayarı bozuk jant-lastik ikilisi belirli hızlarda direksiyonda titreşim oluşturur."
        ),

        // AYDINLATMA
        Parca(
            id = "far",
            ad = "Far",
            kategori = ParcaKategori.AYDINLATMA,
            aciklama = "Gece ve görüşün azaldığı durumlarda ön yolu aydınlatan uzun (100 m) ve kısa (25 m) hüzmeli ön lambalardır.",
            sinavNotu = "Kısa farlar 25 metre, uzun farlar 100 metre aydınlatır; karşıdan araç gelirken veya takip mesafesinde kısa far yakılır."
        ),
        Parca(
            id = "sis_fari",
            ad = "Sis farı",
            kategori = ParcaKategori.AYDINLATMA,
            aciklama = "Yoğun sis, kar ve sağanak yağışta yolu yere yakın ve geniş açıyla aydınlatarak görüşü artıran özel lambalardır.",
            sinavNotu = "Sadece sisli, karlı ve şiddetli yağmurlu havalarda kullanılır; açık havada yakmak karşı sürücülerin gözünü alır ve yasaktır."
        ),
        Parca(
            id = "stop_lambasi",
            ad = "Stop lambası",
            kategori = ParcaKategori.AYDINLATMA,
            aciklama = "Fren pedalına basıldığında aracın arkasında parlak kırmızı yanarak arkadaki sürücüleri yavaşlama konusunda uyarır.",
            sinavNotu = "Frene basıldığında yanmıyorsa fren müşürü arızalı, sigorta atmış veya ampuller patlamış olabilir."
        ),
        Parca(
            id = "sinyal_lambasi",
            ad = "Sinyal lambası",
            kategori = ParcaKategori.AYDINLATMA,
            aciklama = "Dönüş, şerit değiştirme ve park manevralarını diğer sürücülere önceden bildiren sarı/turuncu flaşör lambalardır.",
            sinavNotu = "Şerit değiştirmeden ve dönüşten önce mutlaka verilmelidir; flaşör rölesi arızalanırsa sık veya hiç yanmaz."
        ),

        // KAPORTA
        Parca(
            id = "silecek",
            ad = "Silecek",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "Yağmur, kar ve kirli suyu ön/arka camdan temizleyerek sürücüye kesintisiz görüş alanı sağlar.",
            sinavNotu = "Görüş güvenliği ekipmanıdır; lastikleri sertleştiğinde iz bırakır ve gece sürüşünde ışığı dağıtarak tehlike yaratır."
        ),
        Parca(
            id = "cam_suyu_haznesi",
            ad = "Cam suyu haznesi",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "Ön ve arka camı yıkamak için kullanılan temizleme suyunun motor bölmesindeki deposudur.",
            sinavNotu = "Kış aylarında donmayı önlemek için içine antifrizli cam suyu eklenmesi sınavda sıkça sorulur."
        ),
        Parca(
            id = "kaput",
            ad = "Kaput",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "Motor bölmesinin üstünü kapatan, dış etkenlerden koruyan ve bakım için açılabilen ön gövde panelidir.",
            sinavNotu = "Araç içi kontrol ve sıvı seviyesi (yağ, su, fren hidroliği, cam suyu) bakımları kaput açılarak düz zeminde yapılır."
        ),
        Parca(
            id = "bagaj",
            ad = "Bagaj",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "Yüklerin, stepnenin, kriko, reflektör, ilk yardım çantası ve yangın tüpünün taşındığı arka bölmedir.",
            sinavNotu = "Zorunlu avadanlıkların (2 adet üçgen reflektör, ilk yardım çantası, yangın söndürme cihazı) bulundurulması sorulur."
        ),
        Parca(
            id = "kapi",
            ad = "Kapı",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "Araç kabinine güvenli giriş-çıkış sağlayan ve yan darbelere karşı koruyucu barlar içeren gövde elemanıdır.",
            sinavNotu = "Kapı açılmadan önce mutlaka aynadan arkadan gelen araç, bisiklet ve yayalar kontrol edilmelidir."
        ),
        Parca(
            id = "tampon",
            ad = "Tampon",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "Aracın ön ve arka uçlarında bulunan, düşük hızlı çarpışmalarda darbe enerjisini emen koruyucu parçadır.",
            sinavNotu = "Yaya güvenliği ve hafif darbelerde şasi ile radyatör gibi iç aksamları korumak için tasarlanmıştır."
        ),
        Parca(
            id = "dikiz_aynasi",
            ad = "Dikiz aynası",
            kategori = ParcaKategori.KAPORTA,
            aciklama = "İç ve dış (yan) aynalardan oluşur; sürücünün aracın arka ve yan kör noktalarını takip etmesini sağlar.",
            sinavNotu = "Sürüşe başlamadan önce koltuk ayarı yapıldıktan sonra iç ve dış aynalar mutlaka ayarlanmalıdır."
        ),

        // İÇ MEKÂN
        Parca(
            id = "emniyet_kemeri",
            ad = "Emniyet kemeri",
            kategori = ParcaKategori.IC,
            aciklama = "Kaza veya ani fren anında sürücü ve yolcuları koltuğa sabitleyerek araç dışına fırlamayı ve çarpmayı önleyen pasif güvenlik sistemidir.",
            sinavNotu = "Hem ön hem arka koltuklarda takılması zorunludur; hava yastığının etkili olabilmesi için mutlaka kemer takılı olmalıdır."
        ),
        Parca(
            id = "hava_yastigi",
            ad = "Hava yastığı",
            kategori = ParcaKategori.IC,
            aciklama = "Çarpışma sensörleri tetiklendiğinde milisaniyeler içinde şişerek baş ve göğüs bölgesini direksiyon/torpidodan koruyan sistemdir.",
            sinavNotu = "Emniyet kemerinin alternatifi değil tamamlayıcısıdır; ön yolcu koltuğuna ters bebek koltuğu takılırsa hava yastığı kapatılmalıdır."
        ),
        Parca(
            id = "gosterge_paneli",
            ad = "Gösterge paneli",
            kategori = ParcaKategori.IC,
            aciklama = "Hız, motor devri, yakıt, hararet ve arıza/uyarı ikaz lambalarını sürücüye anlık olarak gösteren bilgi ekranıdır.",
            sinavNotu = "Kırmızı ikaz ışıkları (yağ basıncı, hararet, şarj/akü) seyir halinde yanarsa araç derhal güvenli yerde durdurulup kontak kapatılmalıdır."
        )
    )

    val byId: Map<String, Parca> = all.associateBy { it.id }

    /**
     * Built-in procedural 3D sedan pre-mapped mesh names -> DefaultParts IDs.
     * Ensures immediate interactive exploration, X-ray inspection, hinges, and Part Quiz.
     */
    val defaultProceduralMappings: Map<String, String> = mapOf(
        "kaput_panel" to "kaput",
        "bagaj_kapagi" to "bagaj",
        "sol_on_kapi" to "kapi",
        "sag_on_kapi" to "kapi",
        "on_tampon" to "tampon",
        "arka_tampon" to "tampon",
        "sol_ayna" to "dikiz_aynasi",
        "sag_ayna" to "dikiz_aynasi",
        "on_silecek" to "silecek",
        "cam_suyu_deposu" to "cam_suyu_haznesi",
        "motor_blogu_govde" to "motor_blogu",
        "silindir_kapagi_ust" to "silindir_kapagi",
        "buji_seti" to "buji",
        "radyator_petek" to "radyator",
        "radyator_fani_pervane" to "radyator_fani",
        "termostat_govde" to "termostat",
        "su_pompasi_devirdaim" to "su_pompasi",
        "yag_cubugu_sari" to "yag_cubugu",
        "yag_karteri_alt" to "yag_karteri",
        "hava_filtresi_kutu" to "hava_filtresi",
        "yakit_deposu_arka" to "yakit_deposu",
        "egzoz_manifoldu_boru" to "egzoz_manifoldu",
        "katalitik_konvertor_orta" to "katalitik_konvertor",
        "egzoz_susturucu_arka" to "susturucu",
        "sanziman_kutusu" to "sanziman",
        "kardan_mili_saft" to "kardan_mili",
        "diferansiyel_arka" to "diferansiyel",
        "aku_batarya" to "aku",
        "alternator_sarj" to "alternator",
        "mars_motoru_silindir" to "mars_motoru",
        "fren_hidroligi_kabi" to "fren_hidroligi_haznesi",
        "sol_on_fren_diski" to "fren_diski",
        "sag_on_fren_diski" to "fren_diski",
        "sol_on_kaliper" to "kaliper",
        "sag_on_kaliper" to "kaliper",
        "sol_on_amortisor" to "amortisor",
        "sag_on_amortisor" to "amortisor",
        "sol_on_yay" to "helezon_yay",
        "sol_on_lastik" to "lastik",
        "sag_on_lastik" to "lastik",
        "sol_arka_lastik" to "lastik",
        "sag_arka_lastik" to "lastik",
        "sol_on_jant" to "jant",
        "sag_on_jant" to "jant",
        "sol_far" to "far",
        "sag_far" to "far",
        "on_sis_fari" to "sis_fari",
        "arka_stop_lambasi" to "stop_lambasi",
        "on_sinyal_lambasi" to "sinyal_lambasi",
        "gosterge_paneli_ic" to "gosterge_paneli",
        "direksiyon_hava_yastigi" to "hava_yastigi",
        "emniyet_kemeri_ic" to "emniyet_kemeri",
        "el_freni_kolu" to "el_freni",
        "direksiyon_kutusu_alt" to "direksiyon_kutusu"
    )

    val defaultProceduralHinges: Map<String, HingeConfig> = mapOf(
        "kaput_panel" to HingeConfig(axis = "x", maxAngleDeg = -48f, pivotHint = "back"),
        "bagaj_kapagi" to HingeConfig(axis = "x", maxAngleDeg = 52f, pivotHint = "front"),
        "sol_on_kapi" to HingeConfig(axis = "y", maxAngleDeg = -58f, pivotHint = "front_left"),
        "sag_on_kapi" to HingeConfig(axis = "y", maxAngleDeg = 58f, pivotHint = "front_right")
    )
}
