package com.freewdcmkt.bck.layout.ui.other

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.api.Link
import com.freewdcmkt.bck.components.freewd.FreewdSwitch
import com.freewdcmkt.bck.components.freewd.ItemCard
import com.freewdcmkt.bck.components.ui.CommonItemCard
import com.freewdcmkt.bck.util.dynamicColorFlow
import com.freewdcmkt.bck.util.pureBlackTheme
import com.freewdcmkt.bck.util.setDynamicColor
import com.freewdcmkt.bck.util.setPureBlackTheme
import com.freewdcmkt.bck.util.setShowPreciseTime
import com.freewdcmkt.bck.util.setShowTitleField
import com.freewdcmkt.bck.util.showPreciseDate
import com.freewdcmkt.bck.util.showTitleField
import kotlinx.coroutines.launch

@Composable
fun Settings(onToAboutApp: () -> Unit, onToBrowser: (url: String) -> Unit) {
    val context = LocalContext.current
    val enabledDynamicColors by context.dynamicColorFlow().collectAsState(initial = false)
    val enabledPureBlackTheme by context.pureBlackTheme().collectAsState(initial = false)
    val showPreciseDate by context.showPreciseDate().collectAsState(initial = false)
    val showTitleField by context.showTitleField().collectAsState(initial = false)
    val scope = rememberCoroutineScope()
    val dynamicColorSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val paddingValues = PaddingValues(horizontal = 16.dp, vertical = 6.dp)

//    LaunchedEffect(Unit) {
//        onToBrowser("https://bbs.freewd.top/")
//    }
    //   var testValue by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_hint)) }) }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 15.dp)
                .verticalScroll(rememberScrollState()),

            ) {
            SettingText(stringResource(R.string.setting_privacy_hint))
            CommonItemCard() {
                ItemCard(
                    onClick = { onToBrowser(Link.ExternalUrl.PRIVACY_SETTINGS) },
                    icon = R.drawable.person_lock,
                    name = stringResource(R.string.setting_privacy_settings_hint)
                )

            }
            SettingText(stringResource(R.string.post_hint))
            CommonItemCard(modifier = Modifier.padding(paddingValues)) {
                FreewdSwitch(
                    stringResource(R.string.setting_posting_show_title),
                    checked = showTitleField,
                    onCheckedChange = { scope.launch { context.setShowTitleField(it) } },
                )
                FreewdSwitch(
                    stringResource(R.string.setting_post_date),
                    checked = showPreciseDate,
                    modifier = Modifier.fillMaxWidth(),
                    onCheckedChange = { scope.launch { context.setShowPreciseTime(it) } })
            }
            SettingText(stringResource(R.string.setting_theme_hint))
            CommonItemCard(modifier = Modifier.padding(paddingValues)) {
                FreewdSwitch(
                    stringResource(R.string.setting_enable_dynamic_hint),
                    checked = enabledDynamicColors && dynamicColorSupported,
                    onCheckedChange = { scope.launch { context.setDynamicColor(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = dynamicColorSupported
                )
                FreewdSwitch(
                    stringResource(R.string.setting_black_theme_hint),
                    checked = enabledPureBlackTheme,
                    onCheckedChange = { scope.launch { context.setPureBlackTheme(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SettingText(stringResource(R.string.about_hint))
            CommonItemCard() {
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
}

@Composable
private fun SettingText(text: String) {

    Text(
        fontSize = 12.sp,
        text = text,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SettingSwitchCard(
    text: String,
    description: String?,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    CommonItemCard(
        Modifier.clickable(
            onClick = {
                onCheckedChange(!checked)
            },
            indication = null,
            interactionSource = remember { MutableInteractionSource() }),
        roundDp = 0
    ) {
        FreewdSwitch(
            text = text,
            onCheckedChange = onCheckedChange,
            checked = checked,
            enabled = enabled
        )
        description?.let { Text(text = it, fontSize = 12.sp, color = Color.Gray) }
    }

}