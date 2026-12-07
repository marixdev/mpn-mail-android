package app.k9mail.feature.account.setup.ui.autodiscovery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.k9mail.autodiscovery.api.AutoDiscoveryResult
import app.k9mail.feature.account.setup.R
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import net.thunderbird.components.ui.bolt.atom.CircularProgressIndicator
import net.thunderbird.components.ui.bolt.atom.button.ButtonFilled
import net.thunderbird.components.ui.bolt.atom.button.ButtonText
import net.thunderbird.components.ui.bolt.atom.button.RadioButton
import net.thunderbird.components.ui.bolt.atom.card.CardOutlined
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextBodySmall
import net.thunderbird.components.ui.bolt.atom.text.TextLabelMedium
import net.thunderbird.components.ui.bolt.atom.text.TextTitleLarge
import net.thunderbird.components.ui.bolt.atom.text.TextTitleSmall
import net.thunderbird.components.ui.bolt.molecule.input.PasswordInput
import net.thunderbird.components.ui.bolt.molecule.input.TextInput
import net.thunderbird.components.ui.bolt.theme.BoltTheme

private const val STEP_COUNT = 2

@Composable
internal fun MiniPanelConnectForm(
    onSignIn: (AutoDiscoveryResult.Settings, String) -> Unit,
    modifier: Modifier = Modifier,
    initialServer: String = "",
    initialDirectory: MiniPanelDiscovery.Directory? = null,
    initialMailbox: String = "",
    initialError: Int? = null,
) {
    val scope = rememberCoroutineScope()
    var server by rememberSaveable { mutableStateOf(initialServer) }
    var mailbox by remember { mutableStateOf(initialMailbox) }
    var password by remember { mutableStateOf("") }
    var directory by remember { mutableStateOf(initialDirectory) }
    var domain by remember { mutableStateOf(initialDirectory?.domains?.firstOrNull()) }
    var error by remember { mutableStateOf(initialError) }
    var loading by remember { mutableStateOf(false) }

    val discover: () -> Unit = {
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
    }

    val result = directory
    val step = if (result == null) 1 else 2

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BoltTheme.spacings.double, vertical = BoltTheme.spacings.double),
        verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.triple),
    ) {
        FormHeader(
            step = step,
            title = stringResource(
                if (result == null) R.string.account_setup_mpn_title else R.string.account_setup_mpn_sign_in_title,
            ),
            subtitle = stringResource(
                if (result == null) {
                    R.string.account_setup_mpn_subtitle_server
                } else {
                    R.string.account_setup_mpn_subtitle_account
                },
            ),
        )

        CardOutlined(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BoltTheme.spacings.triple),
                verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.double),
            ) {
                if (result == null) {
                    TextInput(
                        text = server,
                        label = stringResource(R.string.account_setup_mpn_server),
                        onTextChange = {
                            server = it
                            error = null
                        },
                        isEnabled = !loading,
                        contentPadding = PaddingValues(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go,
                        ),
                    )
                    TextBodySmall(
                        text = stringResource(R.string.account_setup_mpn_server_hint),
                        color = BoltTheme.colors.onSurfaceVariant,
                    )
                    error?.let { ErrorMessage(text = stringResource(it)) }
                    if (loading) {
                        LoadingRow(text = stringResource(R.string.account_setup_mpn_loading))
                    } else {
                        ButtonFilled(
                            text = stringResource(R.string.account_setup_mpn_discover),
                            enabled = server.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            onClick = discover,
                        )
                    }
                } else {
                    ConnectedServerRow(
                        host = result.endpoint.host ?: server,
                        onChange = {
                            directory = null
                            domain = null
                            password = ""
                        },
                    )
                    if (result.domains.size > 1) {
                        TextTitleSmall(text = stringResource(R.string.account_setup_mpn_domain))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            for (name in result.domains) {
                                RadioButton(
                                    selected = domain == name,
                                    label = name,
                                    onClick = { domain = name },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    TextInput(
                        text = mailbox,
                        label = stringResource(R.string.account_setup_mpn_mailbox),
                        onTextChange = { mailbox = it.trim().lowercase() },
                        contentPadding = PaddingValues(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    val selectedDomain = domain
                    if (selectedDomain != null && mailbox.isNotBlank()) {
                        TextBodySmall(
                            text = stringResource(
                                R.string.account_setup_mpn_address_preview,
                                "$mailbox@$selectedDomain",
                            ),
                            color = BoltTheme.colors.onSurfaceVariant,
                        )
                    }
                    PasswordInput(
                        password = password,
                        onPasswordChange = { password = it },
                        contentPadding = PaddingValues(),
                    )
                    ButtonFilled(
                        text = stringResource(R.string.account_setup_mpn_sign_in),
                        enabled = domain != null &&
                            MiniPanelDiscovery.mailboxPattern.matches(mailbox) &&
                            password.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        onClick = {
                            domain?.let {
                                onSignIn(result.settings(it, mailbox), password)
                                password = ""
                            }
                        },
                    )
                }
            }
        }

        SecureNote()
    }
}

@Composable
private fun FormHeader(step: Int, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default)) {
        Row(horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.half)) {
            repeat(STEP_COUNT) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            color = if (index < step) BoltTheme.colors.primary else BoltTheme.colors.outlineVariant,
                            shape = BoltTheme.shapes.extraSmall,
                        ),
                )
            }
        }
        TextLabelMedium(
            text = stringResource(R.string.account_setup_mpn_step, step, STEP_COUNT),
            color = BoltTheme.colors.primary,
        )
        TextTitleLarge(text = title)
        TextBodyMedium(text = subtitle, color = BoltTheme.colors.onSurfaceVariant)
    }
}

@Composable
private fun ConnectedServerRow(host: String, onChange: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BoltTheme.colors.surfaceContainerHigh, BoltTheme.shapes.medium)
            .padding(start = BoltTheme.spacings.double, end = BoltTheme.spacings.half),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            tint = BoltTheme.colors.primary,
            modifier = Modifier.size(20.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = BoltTheme.spacings.oneHalf, vertical = BoltTheme.spacings.oneHalf),
        ) {
            TextLabelMedium(
                text = stringResource(R.string.account_setup_mpn_connected_to),
                color = BoltTheme.colors.onSurfaceVariant,
            )
            TextBodyMedium(text = host, maxLines = 1)
        }
        ButtonText(
            text = stringResource(R.string.account_setup_mpn_change_server),
            onClick = onChange,
        )
    }
}

@Composable
private fun ErrorMessage(text: String) {
    TextBodyMedium(
        text = text,
        color = BoltTheme.colors.onErrorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .background(BoltTheme.colors.errorContainer, BoltTheme.shapes.small)
            .padding(BoltTheme.spacings.oneHalf),
    )
}

@Composable
private fun LoadingRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp))
        TextBodyMedium(text = text, modifier = Modifier.padding(start = BoltTheme.spacings.oneHalf))
    }
}

@Composable
private fun SecureNote() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            tint = BoltTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        TextBodySmall(
            text = stringResource(R.string.account_setup_mpn_secure_note),
            color = BoltTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = BoltTheme.spacings.half),
        )
    }
}
