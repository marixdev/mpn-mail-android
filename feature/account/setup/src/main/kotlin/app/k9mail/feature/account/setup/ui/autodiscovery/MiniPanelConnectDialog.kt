package app.k9mail.feature.account.setup.ui.autodiscovery

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.k9mail.autodiscovery.api.AutoDiscoveryResult
import app.k9mail.feature.account.setup.R
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import net.thunderbird.components.ui.bolt.atom.button.ButtonText
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.molecule.input.TextInput
import net.thunderbird.components.ui.bolt.organism.AlertDialog

@Composable
internal fun MiniPanelConnectDialog(
    onAccountSelected: (AutoDiscoveryResult.Settings) -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var server by remember { mutableStateOf("") }
    var mailbox by remember { mutableStateOf("") }
    var directory by remember { mutableStateOf<MiniPanelDiscovery.Directory?>(null) }
    var domain by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<Int?>(null) }
    var loading by remember { mutableStateOf(false) }

    AlertDialog(
        title = stringResource(R.string.account_setup_mpn_title),
        confirmText = stringResource(
            if (directory == null) R.string.account_setup_mpn_discover else android.R.string.ok,
        ),
        confirmButtonEnabled = !loading && if (directory == null) {
            server.isNotBlank()
        } else {
            domain != null && MiniPanelDiscovery.mailboxPattern.matches(mailbox)
        },
        dismissText = stringResource(android.R.string.cancel),
        onDismissClick = onDismiss,
        onDismissRequest = onDismiss,
        onConfirmClick = {
            val result = directory
            if (result != null) {
                val selectedDomain = domain
                if (selectedDomain != null) onAccountSelected(result.settings(selectedDomain, mailbox))
            } else {
                scope.launch {
                    val endpoint = try {
                        MiniPanelDiscovery.endpoint(server)
                    } catch (_: Exception) {
                        error = R.string.account_setup_mpn_invalid_address
                        return@launch
                    }
                    loading = true
                    error = null
                    try {
                        val found = MiniPanelDiscovery.load(endpoint)
                        if (found.domains.isEmpty()) {
                            error = R.string.account_setup_mpn_no_domains
                        } else {
                            directory = found
                            domain = found.domains.singleOrNull()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: SSLException) {
                        error = R.string.account_setup_mpn_tls_error
                    } catch (_: Exception) {
                        error = R.string.account_setup_mpn_connection_error
                    } finally {
                        loading = false
                    }
                }
            }
        },
    ) {
        Column {
            val result = directory
            if (result == null) {
                TextInput(
                    text = server,
                    label = stringResource(R.string.account_setup_mpn_server),
                    onTextChange = { server = it },
                    isEnabled = !loading,
                )
                if (loading) TextBodyMedium(text = stringResource(R.string.account_setup_mpn_loading))
                error?.let { TextBodyMedium(text = stringResource(it)) }
            } else {
                TextBodyMedium(text = stringResource(R.string.account_setup_mpn_domain))
                Column(modifier = Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState())) {
                    for (name in result.domains) {
                        ButtonText(
                            text = if (domain == name) "✓ $name" else name,
                            onClick = { domain = name },
                        )
                    }
                }
                TextInput(
                    text = mailbox,
                    label = stringResource(R.string.account_setup_mpn_mailbox),
                    onTextChange = { mailbox = it.trim().lowercase() },
                )
            }
        }
    }
}
