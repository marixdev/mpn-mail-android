package app.k9mail.feature.account.setup.ui.autodiscovery

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import app.k9mail.core.ui.compose.testing.ComposeTest
import app.k9mail.core.ui.compose.testing.setContentWithTheme
import app.k9mail.feature.account.common.ui.AppTitleTopHeader
import app.k9mail.feature.account.common.ui.WizardNavigationBar
import app.k9mail.feature.account.common.ui.WizardNavigationBarState
import app.k9mail.feature.account.setup.R
import java.io.File
import java.net.URI
import net.thunderbird.components.ui.bolt.atom.Surface
import net.thunderbird.core.common.net.Hostname
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w400dp-h860dp-xxhdpi")
class MiniPanelScreenshotTest : ComposeTest() {

    private val directory = MiniPanelDiscovery.Directory(
        domains = listOf("congty.vn", "chinhanh.congty.vn"),
        imap = Hostname("mail.congty.vn"),
        smtp = Hostname("mail.congty.vn"),
        endpoint = URI("https://mail.congty.vn/.well-known/mpn-mail/v1.json"),
    )

    @Test
    fun step1_server() = capture("01-server") {
        MiniPanelConnectForm(onSignIn = { _, _ -> }, initialServer = "mail.congty.vn")
    }

    @Test
    fun step1_error() = capture("02-error") {
        MiniPanelConnectForm(
            onSignIn = { _, _ -> },
            initialServer = "mail.sai-ten",
            initialError = R.string.account_setup_mpn_connection_error,
        )
    }

    @Test
    fun step2_account() = capture("03-account") {
        MiniPanelConnectForm(onSignIn = { _, _ -> }, initialDirectory = directory, initialMailbox = "nguyenvan.a")
    }

    private fun capture(name: String, form: @Composable () -> Unit) = runComposeTest {
        setContentWithTheme {
            Surface(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        AppTitleTopHeader(title = "MPN Mail")
                        Spacer(modifier = Modifier.weight(1f))
                        form()
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    WizardNavigationBar(
                        onNextClick = {},
                        onBackClick = {},
                        state = WizardNavigationBarState(showNext = false),
                    )
                }
            }
        }
        waitForIdle()
        val bitmap = onRoot().captureToImage().asAndroidBitmap()
        val out = File("build/screenshots/mpn-login-$name.png")
        out.parentFile?.mkdirs()
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
