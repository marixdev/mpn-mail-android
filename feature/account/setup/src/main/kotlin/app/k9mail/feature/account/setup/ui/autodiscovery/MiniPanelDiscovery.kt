package app.k9mail.feature.account.setup.ui.autodiscovery

import app.k9mail.autodiscovery.api.AuthenticationType
import app.k9mail.autodiscovery.api.AutoDiscoveryResult
import app.k9mail.autodiscovery.api.ConnectionSecurity
import app.k9mail.autodiscovery.api.ImapServerSettings
import app.k9mail.autodiscovery.api.SmtpServerSettings
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.thunderbird.core.common.net.Hostname
import net.thunderbird.core.common.net.Port
import org.json.JSONObject

internal object MiniPanelDiscovery {
    private const val PATH = "/.well-known/mpn-mail/v1.json"
    private const val MAX_BODY_SIZE = 64 * 1024
    private const val TIMEOUT_MS = 8_000
    private const val MAX_DOMAINS = 50
    private val domainPattern = Regex("[a-z0-9-]+(?:\\.[a-z0-9-]+)+")
    val mailboxPattern = Regex("[a-z0-9][a-z0-9._+\\-]{0,63}")

    fun endpoint(server: String): URI {
        val input = server.trim()
        val value = URI(if ("://" in input) input else "https://$input")
        require(value.scheme == "https" && value.host != null && value.rawUserInfo == null)
        require(value.rawPath.isEmpty() || value.rawPath == "/")
        require(value.rawQuery == null && value.rawFragment == null)
        require(value.port == -1 || value.port in 1..65535)
        return URI("https", null, value.host, value.port, PATH, null, null)
    }

    suspend fun load(endpoint: URI): Directory = withContext(Dispatchers.IO) {
        val connection = endpoint.toURL().openConnection() as HttpsURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty("Accept", "application/json")
        try {
            if (connection.responseCode != 200) throw IOException("Discovery request failed")
            val data = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(4096)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (data.size() + count > MAX_BODY_SIZE) throw IOException("Discovery response is too large")
                    data.write(buffer, 0, count)
                }
            }
            parse(endpoint, JSONObject(data.toByteArray().toString(Charsets.UTF_8)))
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(endpoint: URI, response: JSONObject): Directory {
        require(response.getInt("version") == 1)
        val domains = response.getJSONArray("domains")
        require(domains.length() <= MAX_DOMAINS)
        val names = List(domains.length()) { domains.getString(it) }
        require(names.all { it.length <= 253 && domainPattern.matches(it) })
        if (names.isEmpty()) return Directory(emptyList(), null, null, endpoint)
        val imap = response.getJSONObject("imap")
        val smtp = response.getJSONObject("smtp")
        require(imap.getInt("port") == 993 && imap.getString("security") == "tls")
        require(smtp.getInt("port") == 587 && smtp.getString("security") == "starttls")
        return Directory(
            names.distinct(),
            Hostname(imap.getString("host")),
            Hostname(smtp.getString("host")),
            endpoint,
        )
    }

    data class Directory(
        val domains: List<String>,
        val imap: Hostname?,
        val smtp: Hostname?,
        val endpoint: URI,
    ) {
        fun settings(domain: String, mailbox: String): AutoDiscoveryResult.Settings {
            require(domain in domains && mailboxPattern.matches(mailbox))
            val address = "$mailbox@$domain"
            val auth = listOf(AuthenticationType.PasswordCleartext)
            return AutoDiscoveryResult.Settings(
                incomingServerSettings = ImapServerSettings(
                    requireNotNull(imap), Port(993), ConnectionSecurity.TLS, auth, address,
                ),
                outgoingServerSettings = SmtpServerSettings(
                    requireNotNull(smtp), Port(587), ConnectionSecurity.StartTLS, auth, address,
                ),
                isTrusted = true,
                source = endpoint.toString(),
            )
        }
    }
}
