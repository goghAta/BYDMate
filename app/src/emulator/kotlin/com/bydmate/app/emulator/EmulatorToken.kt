package com.bydmate.app.emulator

import java.net.URLDecoder
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * The access token of the panel bridge ([EmulatorBridge]): carried in the URL's `k` query
 * parameter by both the page request and the page's WebSocket. Pure JVM, so the rules are
 * unit-tested without a server.
 */
internal object EmulatorToken {

    private const val TOKEN_BYTES = 16

    /** 32 lowercase hex characters from a CSPRNG — 128 bits, far beyond guessing over Wi-Fi. */
    fun generate(random: SecureRandom = SecureRandom()): String =
        ByteArray(TOKEN_BYTES).also(random::nextBytes).joinToString("") { "%02x".format(it) }

    /** The query that carries [token]: `?k=<token>`, to append to the panel URL. */
    fun query(token: String): String = "?k=$token"

    /** The URI without its query and fragment — what the server routes on. */
    fun path(uri: String): String = uri.substringBefore('?').substringBefore('#')

    /**
     * The request URI as seen by the token check: NanoHTTPD strips the query into its own
     * field (`session.uri` is the bare path), so the `?k=…` must be glued back before the
     * check — otherwise the token never reaches it and every request is refused.
     */
    fun requestUri(uri: String, queryString: String?): String =
        if (queryString.isNullOrEmpty()) uri else "$uri?$queryString"

    /**
     * True when [uri] carries exactly [token] in its `k` parameter. Compared in constant time:
     * a wrong token must not be distinguishable from an almost-right one by response speed.
     */
    fun isAuthorized(uri: String, token: String): Boolean {
        val query = uri.substringAfter('?', "").substringBefore('#')
        return query.split('&').any { param ->
            val name = param.substringBefore('=')
            val value = param.substringAfter('=', "")
            name == "k" && constantTimeEquals(decode(value), token)
        }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean =
        MessageDigest.isEqual(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))

    private fun decode(value: String): String = runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)
}
