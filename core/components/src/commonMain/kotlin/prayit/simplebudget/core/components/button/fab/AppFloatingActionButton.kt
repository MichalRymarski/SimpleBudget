package prayit.simplebudget.core.components.button.fab

import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import prayit.simplebudget.core.components.theme.MParafiaTheme
import prayit.simplebudget.core.utils.DeviceClass
import prayit.simplebudget.core.utils.PhonePreviews
import prayit.simplebudget.core.utils.TabletPreviews

@Composable
fun AppFloatingActionButton(
    deviceClass: DeviceClass,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    when (deviceClass) {
        DeviceClass.TabletPortrait,
        DeviceClass.TabletLandscape,
        DeviceClass.LargeTabletDesktop -> LargeFloatingActionButton(onClick = onClick) { content() }
        else -> AppSmallFloatingButton(onClick = onClick) { content() }
    }
}

@PhonePreviews
@Composable
private fun AppFloatingActionButtonPreview() {
    MParafiaTheme {
        AppFloatingActionButton(
            deviceClass = DeviceClass.PhonePortrait,
            onClick = {},
        ) {
            Text("+")
        }
    }
}

@TabletPreviews
@Composable
private fun AppFloatingActionButtonTabletPreview() {
    MParafiaTheme {
        AppFloatingActionButton(
            deviceClass = DeviceClass.TabletPortrait,
            onClick = {},
        ) {
            Text("+")
        }
    }
}
