package app.k9mail.feature.account.setup.ui.autodiscovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.k9mail.autodiscovery.api.AutoDiscoveryResult
import app.k9mail.feature.account.setup.R
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import net.thunderbird.components.ui.bolt.atom.button.ButtonFilled
import net.thunderbird.components.ui.bolt.atom.button.ButtonText
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.molecule.input.PasswordInput
import net.thunderbird.components.ui.bolt.molecule.input.TextInput
import net.thunderbird.components.ui.bolt.theme.BoltTheme

@Composable
internal fun MiniPanelConnectForm(
    onSignIn: (AutoDiscoveryResult.Settings, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var server by rememberSaveable { mutableStateOf("") }
    var mailbox by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var directory by remember { mutableStateOf<MiniPanelDiscovery.Directory?>(null) }
    var domain by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<Int?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default),
    ) {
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
            ButtonFilled(
                text = stringResource(R.string.account_setup_mpn_discover),
                enabled = server.isNotBlank() && !loading,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    loading = true
                    error = null
                    scope.launch {
                        try {
                            val endpoint = try {
                                MiniPanelDiscovery.endpoint(server)
                            } catch (_: Exception) {
                                error = R.string.account_setup_mpn_invalid_address
                                return@launch
                            }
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
                },
            )
        } else {
            if (result.domains.size == 1) {
                TextBodyMedium(text = result.domains.single())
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
            }
            TextInput(
                text = mailbox,
                label = stringResource(R.string.account_setup_mpn_mailbox),
                onTextChange = { mailbox = it.trim().lowercase() },
            )
            PasswordInput(password = password, onPasswordChange = { password = it })
            ButtonFilled(
                text = stringResource(R.string.account_setup_mpn_sign_in),
                enabled = domain != null && MiniPanelDiscovery.mailboxPattern.matches(mailbox) && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    domain?.let {
                        onSignIn(result.settings(it, mailbox), password)
                        password = ""
                    }
                },
            )
            ButtonText(
                text = stringResource(R.string.account_setup_mpn_server),
                onClick = {
                    directory = null
                    domain = null
                    password = ""
                },
            )
        }
    }
}
