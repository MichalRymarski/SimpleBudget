package prayit.simplebudget.core.components.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import prayit.simplebudget.core.components.theme.MParafiaTheme
import prayit.simplebudget.core.utils.DeviceClass
import prayit.simplebudget.core.utils.PhonePreviews
import prayit.simplebudget.core.utils.TabletPreviews

data class NavigationItem(
    val label: @Composable () -> Unit,
    val icon: @Composable () -> Unit = {},
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun BaseScreen(
    deviceClass: DeviceClass,
    items: List<NavigationItem> = emptyList(),
    floatingActionButton: @Composable (() -> Unit)? = null,
    topBar: @Composable (() -> Unit)? = null,
    content: @Composable (Modifier) -> Unit,
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val snackbarType = LocalSnackbarType.current

    val snackbarContainer: @Composable () -> Unit = {
        SnackbarHost(
            hostState = snackbarHostState,
            snackbar = { data ->
                val containerColor = when (snackbarType) {
                    SnackbarType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
                    SnackbarType.ERROR -> MaterialTheme.colorScheme.errorContainer
                }
                val contentColor = when (snackbarType) {
                    SnackbarType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
                    SnackbarType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
                }
                Snackbar(
                    snackbarData = data,
                    containerColor = containerColor,
                    contentColor = contentColor,
                )
            },
        )
    }

    if (deviceClass.isCompact) {
        Scaffold(
            topBar = { topBar?.invoke() },
            bottomBar = {
                if (items.isNotEmpty()) {
                    NavigationBar {
                        items.forEach { item ->
                            NavigationBarItem(
                                icon = item.icon,
                                label = item.label,
                                selected = item.selected,
                                onClick = item.onClick,
                            )
                        }
                    }
                }
            },
            floatingActionButton = { floatingActionButton?.invoke() },
            snackbarHost = snackbarContainer,
        ) { paddingValues ->
            content(Modifier.padding(paddingValues))
        }
    } else {
        Scaffold(
            modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars),
            topBar = { topBar?.invoke() },
            floatingActionButton = { floatingActionButton?.invoke() },
            snackbarHost = snackbarContainer,
        ) { paddingValues ->
            Row(Modifier.padding(paddingValues)) {
                if (items.isNotEmpty()) {
                    NavigationRail(Modifier.fillMaxHeight()) {
                        items.forEach { item ->
                            NavigationRailItem(
                                icon = item.icon,
                                label = item.label,
                                selected = item.selected,
                                onClick = item.onClick,
                            )
                        }
                    }
                }
                content(Modifier.weight(1f))
            }
        }
    }
}

private val PreviewNavItems = listOf(
    NavigationItem(label = { Text("Home") }, selected = true, onClick = {}),
    NavigationItem(label = { Text("Settings") }, selected = false, onClick = {}),
)

@PhonePreviews
@Composable
private fun BaseScreenPreview() {
    MParafiaTheme {
        BaseScreen(
            deviceClass = DeviceClass.PhonePortrait,
            items = PreviewNavItems,
        ) { modifier ->
            Text("Content", modifier = modifier)
        }
    }
}

@TabletPreviews
@Composable
private fun BaseScreenTabletPreview() {
    MParafiaTheme {
        BaseScreen(
            deviceClass = DeviceClass.TabletPortrait,
            items = PreviewNavItems,
        ) { modifier ->
            Text("Content", modifier = modifier)
        }
    }
}
