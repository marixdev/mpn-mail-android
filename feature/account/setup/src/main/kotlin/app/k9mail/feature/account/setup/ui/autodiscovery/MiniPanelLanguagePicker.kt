package app.k9mail.feature.account.setup.ui.autodiscovery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.k9mail.feature.account.setup.R
import java.util.Locale
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyLarge
import net.thunderbird.components.ui.bolt.atom.text.TextLabelLarge
import net.thunderbird.components.ui.bolt.atom.text.TextLabelMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/**
 * Changes the app language. Implemented by the app module, which owns the language preference
 * and recreates activities when it changes.
 */
interface AppLanguageSwitcher {
    fun currentLanguage(): String
    fun setLanguage(code: String)
}

internal data class AppLanguageOption(val code: String, val shortLabel: String, val nativeName: String)

internal val miniPanelLanguages = listOf(
    AppLanguageOption("en", "EN", "English"),
    AppLanguageOption("vi", "VI", "Tiếng Việt"),
    AppLanguageOption("zh_CN", "ZH", "简体中文"),
    AppLanguageOption("ja", "JA", "日本語"),
    AppLanguageOption("ko", "KO", "한국어"),
    AppLanguageOption("de", "DE", "Deutsch"),
    AppLanguageOption("fr", "FR", "Français"),
    AppLanguageOption("es", "ES", "Español"),
    AppLanguageOption("pt_BR", "PT", "Português (Brasil)"),
    AppLanguageOption("in", "ID", "Bahasa Indonesia"),
    AppLanguageOption("ru", "RU", "Русский"),
    AppLanguageOption("tr", "TR", "Türkçe"),
    AppLanguageOption("th", "TH", "ไทย"),
    AppLanguageOption("fil", "FIL", "Filipino"),
)

private val languageAliases = mapOf("id" to "in", "tl" to "fil", "zh" to "zh_CN", "pt" to "pt_BR")

internal fun resolveLanguageOption(appLanguage: String, locale: Locale = Locale.getDefault()): AppLanguageOption {
    miniPanelLanguages.firstOrNull { it.code == appLanguage }?.let { return it }
    val language = appLanguage.ifEmpty { locale.language }.substringBefore('_')
    val code = languageAliases[language] ?: language
    return miniPanelLanguages.firstOrNull { it.code == code } ?: miniPanelLanguages.first()
}

@Composable
internal fun MiniPanelLanguagePicker(
    selected: AppLanguageOption,
    onSelect: (AppLanguageOption) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val description = stringResource(R.string.account_setup_mpn_language)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .background(BoltTheme.colors.surfaceContainerHigh, BoltTheme.shapes.small)
                .clickable(role = Role.DropdownList, onClickLabel = description) { expanded = true }
                .padding(horizontal = BoltTheme.spacings.oneHalf),
            horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.half),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                tint = BoltTheme.colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            TextLabelLarge(text = selected.shortLabel)
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                tint = BoltTheme.colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            for (option in miniPanelLanguages) {
                val isSelected = option.code == selected.code
                DropdownMenuItem(
                    text = { TextBodyLarge(text = option.nativeName) },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                tint = BoltTheme.colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else {
                        null
                    },
                    modifier = if (isSelected) {
                        Modifier.background(BoltTheme.colors.surfaceContainerHigh)
                    } else {
                        Modifier
                    },
                    onClick = {
                        expanded = false
                        if (!isSelected) onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
internal fun MiniPanelFooter(year: Int, modifier: Modifier = Modifier) {
    TextLabelMedium(
        text = stringResource(R.string.account_setup_mpn_copyright, year),
        color = BoltTheme.colors.onSurfaceVariant,
        modifier = modifier,
    )
}
