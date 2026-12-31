package com.freewdcmkt.bck.api

private const val WEB_BASE = "https://community.freewd.top/"
private const val BBS_BASE = "https://bbs.freewd.top/"

object Link {
    const val FEED_LINK = "https://bbs.freewd.top/#/post/"
    fun feedLink(id: Int) = "$FEED_LINK$id"
    const val GITHUB_LINK = "https://github.com/blockcarft4979"

    object DocumentsWeb {
        private const val DOCUMENT = "${WEB_BASE}documents/pages/"
        const val AGREEMENT = "${DOCUMENT}agreement"
        const val FAQ_URL = "${DOCUMENT}faq"

    }

    object ExternalUrl {
        const val PRIVACY_SETTINGS = "${BBS_BASE}privacy_settings?inapp=1"
    }
}

object AvatarUrl {
    private const val AVATAR_API = "https://app.freewd.top/api/v2/avatar.php"

    /** 按 uid 生成头像地址（接口未返回 avatar 时的兜底）。 */
    fun userAvatarUrl(uid: Int, size: Int = 100): String =
        "$AVATAR_API?uid=$uid&s=$size"

    /** 仅用于登录/注册页输入 QQ 时的头像预览；接口数据统一使用 avatar 字段。 */
    fun qqAvatarUrl(qq: String, size: Int = 100): String =
        "$AVATAR_API?qq=$qq&s=$size"
}