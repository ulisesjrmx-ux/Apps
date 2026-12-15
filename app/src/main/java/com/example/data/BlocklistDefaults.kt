package com.example.data

import java.text.Normalizer

object BlocklistDefaults {

    val adultDomains: Set<String> = setOf(
        "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "redtube.com",
        "youporn.com", "tube8.com", "spankbang.com", "eporner.com", "hqporner.com",
        "beeg.com", "txxx.com", "porntrex.com", "tnaflix.com", "sunporno.com",
        "drtuber.com", "nuvid.com", "ixxx.com", "fuq.com", "porn.com",
        "brazzers.com", "bangbros.com", "naughtyamerica.com", "realitykings.com",
        "chaturbate.com", "stripchat.com", "bongacams.com", "cam4.com", "myfreecams.com",
        "livejasmin.com", "camsoda.com", "onlyfans.com", "fansly.com", "manyvids.com",
        "rule34.xxx", "nhentai.net", "hanime.tv", "hentaihaven.xxx", "e621.net",
        "gelbooru.com", "danbooru.donmai.us", "sankakucomplex.com", "hitomi.la",
        "erome.com", "fapello.com", "coomer.su", "kemono.su", "motherless.com",
        "efukt.com", "heavy-r.com", "xmoviesforyou.com", "yespornplease.sx",
        "porndoe.com", "pornone.com", "pornzog.com", "4tube.com", "vporn.com",
        "thumbzilla.com", "daftsex.com", "sxyprn.com", "javhd.com", "missav.com",
        "jable.tv", "supjav.com", "njav.tv", "porn300.com", "serviporno.com",
        "petardas.com", "torbe.com", "putalocura.com", "cumlouder.com", "conejox.com",
        "pichacorta.com", "babosas.com", "videosxxx.com", "sexmex.xxx", "fakings.com"
    )

    val adultKeywords: List<String> = listOf(
        "porno", "pornografia", "pornography", "pornhub", "xvideos", "xnxx",
        "xhamster", "redtube", "youporn", "spankbang", "chaturbate", "stripchat",
        "hentai", "rule34", "nhentai", "onlyfans", "nsfw", "xxx",
        "videos xxx", "sexo gratis", "ver porno", "paginas porno", "porno gratis",
        "sexo anal", "mamadas", "follando", "tetas", "culonas", "milf porn",
        "stepmom porn", "hardcore porn", "amateur porn", "camgirl", "webcam sex",
        "live sex", "escort girls", "putas", "prostitutas", "erome", "fapello",
        "nudes leak", "pack filtrado", "incesto porno", "teen porn"
    )

    val browserPackages: Set<String> = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "org.mozilla.firefox",
        "org.mozilla.fenix",
        "org.mozilla.focus",
        "com.brave.browser",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.gx",
        "com.microsoft.emmx",
        "com.sec.android.app.sbrowser",
        "com.duckduckgo.mobile.android",
        "com.kiwibrowser.browser",
        "com.vivaldi.browser",
        "com.UCMobile.intl",
        "com.mi.globalbrowser",
        "com.yandex.browser"
    )

    val incognitoIndicators: List<String> = listOf(
        "estas en modo incognito",
        "you've gone incognito",
        "pestana de incognito",
        "incognito tab",
        "nueva pestana privada",
        "new private tab",
        "navegacion privada",
        "modo secreto",
        "secret mode",
        "inprivate",
        "pestana inprivate",
        "fire button",
        "firefox focus"
    )

    val socialSearchPackages: Set<String> = setOf(
        "com.reddit.frontpage",
        "com.twitter.android",
        "org.telegram.messenger",
        "org.telegram.plus",
        "com.google.android.youtube",
        "com.google.android.googlequicksearchbox"
    )

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .trim()
    }
}
