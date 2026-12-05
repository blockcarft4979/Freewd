package com.freewdcmkt.bck.api

private const val WEB_BASE = "https://community.freewd.top/"

object Link {
    const val FEED_LINK = "https://bbs.freewd.top/#/post/"
    fun feedLink(id: Int) = "$FEED_LINK$id"
    const val GITHUB_LINK = "https://github.com/blockcarft4979"

    object DocumentsWeb {
        private const val DOCUMENT = "${WEB_BASE}documents/pages/"
        const val AGREEMENT = "${DOCUMENT}agreement"
        const val FAQ_URL = "${DOCUMENT}faq"

    }
}

fun userAvatarUrl(qq: String): String = "https://q.qlogo.cn/headimg_dl?dst_uin=$qq&spec=640"