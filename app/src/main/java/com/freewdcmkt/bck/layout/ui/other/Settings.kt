package com.freewdcmkt.bck.layout.ui.other

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.api.Link
import com.freewdcmkt.bck.components.freewd.FreewdBottomSheetDialog
import com.freewdcmkt.bck.components.freewd.ItemCard
import com.freewdcmkt.bck.components.ui.CommonItemCard
import com.freewdcmkt.bck.util.AppLanguage
import com.freewdcmkt.bck.util.AppLanguageManager
import com.freewdcmkt.bck.util.AppThemeMode
import com.freewdcmkt.bck.util.dynamicColorFlow
import com.freewdcmkt.bck.util.findActivity
import com.freewdcmkt.bck.util.launchScreenFlow
import com.freewdcmkt.bck.util.pureBlackTheme
import com.freewdcmkt.bck.util.setDynamicColor
import com.freewdcmkt.bck.util.setLaunchScreen
import com.freewdcmkt.bck.util.setPureBlackTheme
import com.freewdcmkt.bck.util.setShowPreciseTime
import com.freewdcmkt.bck.util.setShowTitleField
import com.freewdcmkt.bck.util.setThemeMode
import com.freewdcmkt.bck.util.showPreciseDate
import com.freewdcmkt.bck.util.showTitleField
import com.freewdcmkt.bck.util.themeModeFlow
import kotlinx.coroutines.launch

@Composable
fun Settings(onToAboutApp: () -> Unit, onToBrowser: (url: String) -> Unit) {
    val context = LocalContext.current
    val enabledDynamicColors by context.dynamicColorFlow().collectAsState(initial = false)
    val enabledPureBlackTheme by context.pureBlackTheme().collectAsState(initial = false)
    val themeMode by context.themeModeFlow().collectAsState(initial = AppThemeMode.SYSTEM)
    val showPreciseDate by context.showPreciseDate().collectAsState(initial = false)
    val showTitleField by context.showTitleField().collectAsState(initial = false)
    val showLaunchScreen by context.launchScreenFlow().collectAsState(initial = true)
    val currentLanguage = remember(context) { AppLanguageManager.getLanguage(context) }
    var showAppearanceDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val dynamicColorSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val appearanceOptions = listOf(
        AppThemeMode.SYSTEM to stringResource(R.string.setting_appearance_system),
        AppThemeMode.LIGHT to stringResource(R.string.setting_appearance_light),
        AppThemeMode.DARK to stringResource(R.string.setting_appearance_dark),
    )
    val languageOptions = listOf(
        AppLanguage.SYSTEM to stringResource(R.string.language_follow_system),
        AppLanguage.SIMPLIFIED_CHINESE to stringResource(R.string.language_zh_cn),
        AppLanguage.TRADITIONAL_CHINESE to stringResource(R.string.language_zh_tw),
        AppLanguage.ENGLISH to stringResource(R.string.language_en),
        AppLanguage.JAPANESE to stringResource(R.string.language_ja),
        AppLanguage.KOREAN to stringResource(R.string.language_ko),
    )

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_hint)) }) }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 15.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            SettingText(stringResource(R.string.setting_general_hint))
            CommonItemCard {
                SettingSwitchItem(
                    icon = R.drawable.baseline_wallpaper_24,
                    text = stringResource(R.string.setting_launch_screen_hint),
                    checked = showLaunchScreen,
                    onCheckedChange = { scope.launch { context.setLaunchScreen(it) } }
                )
            }
            SettingText(stringResource(R.string.setting_privacy_hint))
            CommonItemCard {
                ItemCard(
                    onClick = { onToBrowser(Link.ExternalUrl.PRIVACY_SETTINGS) },
                    icon = R.drawable.person_lock,
                    name = stringResource(R.string.setting_privacy_settings_hint)
                )
            }
            SettingText(stringResource(R.string.post_hint))
            CommonItemCard {
                SettingSwitchItem(
                    icon = R.drawable.baseline_title_24,
                    text = stringResource(R.string.setting_posting_show_title),
                    checked = showTitleField,
                    onCheckedChange = { scope.launch { context.setShowTitleField(it) } }
                )
                SettingSwitchItem(
                    icon = R.drawable.baseline_schedule_24,
                    text = stringResource(R.string.setting_post_date),
                    checked = showPreciseDate,
                    onCheckedChange = { scope.launch { context.setShowPreciseTime(it) } }
                )
            }
            SettingText(stringResource(R.string.setting_theme_hint))
            CommonItemCard {
                ItemCard(
                    onClick = { showAppearanceDialog = true },
                    icon = R.drawable.ic_appearance,
                    name = stringResource(R.string.setting_appearance_hint),
                    summary = stringResource(themeMode.labelRes),
                    isShowArrow = false
                )
                SettingSwitchItem(
                    icon = R.drawable.baseline_palette_24,
                    text = stringResource(R.string.setting_enable_dynamic_hint),
                    checked = enabledDynamicColors && dynamicColorSupported,
                    onCheckedChange = { scope.launch { context.setDynamicColor(it) } },
                    enabled = dynamicColorSupported
                )
                SettingSwitchItem(
                    icon = R.drawable.baseline_dark_mode_24,
                    text = stringResource(R.string.setting_black_theme_hint),
                    checked = enabledPureBlackTheme,
                    onCheckedChange = { scope.launch { context.setPureBlackTheme(it) } }
                )
            }
            SettingText(stringResource(R.string.setting_language_hint))
            CommonItemCard {
                ItemCard(
                    onClick = { showLanguageDialog = true },
                    icon = R.drawable.ic_language,
                    name = stringResource(R.string.setting_language_title),
                    summary = stringResource(currentLanguage.labelRes),
                    isShowArrow = false
                )
            }
            SettingText(stringResource(R.string.about_hint))
            CommonItemCard {
                ItemCard(
                    icon = R.drawable.about,
                    name = stringResource(R.string.about_app_hint),
                    onClick = onToAboutApp
                )
                ItemCard(
                    icon = R.drawable.faq,
                    name = stringResource(R.string.help_hint),
                    onClick = { onToBrowser(Link.DocumentsWeb.FAQ_URL) }
                )
            }
        }
    }

    if (showAppearanceDialog) {
        SingleChoiceBottomSheet(
            title = stringResource(R.string.setting_appearance_hint),
            options = appearanceOptions,
            selected = themeMode,
            onSelect = { mode ->
                showAppearanceDialog = false
                scope.launch { context.setThemeMode(mode) }
            },
            onDismiss = { showAppearanceDialog = false }
        )
    }

    if (showLanguageDialog) {
        SingleChoiceBottomSheet(
            title = stringResource(R.string.setting_language_title),
            options = languageOptions,
            selected = currentLanguage,
            onSelect = { language ->
                showLanguageDialog = false
                if (language != currentLanguage) {
                    AppLanguageManager.setLanguage(context, language)
                    context.findActivity()?.recreate()
                }
            },
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun <T> SingleChoiceBottomSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    FreewdBottomSheetDialog(onDismiss = onDismiss) { dismissRequest ->
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        options.forEach { (value, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = value == selected,
                        onClick = {
                            onSelect(value)
                            dismissRequest()
                        },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = value == selected,
                    onClick = null
                )
                Spacer(Modifier.width(8.dp))
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun SettingText(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 6.dp)
    )
}

/**
 * 设置项里的开关行：图标 / 文案 / 开关的尺寸、间距、内边距与 [ItemCard] 保持一致，
 * 这样同一张卡片里「可点击项」和「开关项」能对齐。
 */
@Composable
private fun SettingSwitchItem(
    icon: Int,
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                onCheckedChange(!checked)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            // 上下只留 4dp：Material3 的 Switch 自带 48dp 最小触控高度，
            // 若再叠 16dp 内边距会变成 80dp，比 ItemCard 的 56dp 高一截。
            // 48 + 4 + 4 = 56dp，与 ItemCard 行高一致。
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            contentDescription = null,
            painter = painterResource(icon),
            tint = contentColor
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = contentColor,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = { value ->
                onCheckedChange(value)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            enabled = enabled
        )
    }
}
