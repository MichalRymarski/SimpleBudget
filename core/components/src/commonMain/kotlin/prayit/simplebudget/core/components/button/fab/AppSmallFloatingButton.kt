package prayit.simplebudget.core.components.button.fab

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import prayit.simplebudget.core.components.theme.MParafiaTheme
import prayit.simplebudget.core.utils.PhonePreviews
import prayit.simplebudget.core.utils.TabletPreviews


@Composable
internal fun AppSmallFloatingButton(onClick: () -> Unit, content: @Composable (() -> Unit)) {
    FloatingActionButton(onClick = onClick) { content() }
}

@PhonePreviews
@Composable
private fun AppSmallFloatingButtonPreview() {
    MParafiaTheme {
        AppSmallFloatingButton(onClick = {}) {
            Text("+")
        }
    }
}

@TabletPreviews
@Composable
private fun AppSmallFloatingButtonTabletPreview() {
    MParafiaTheme {
        AppSmallFloatingButton(onClick = {}) {
            Text("+")
        }
    }
}