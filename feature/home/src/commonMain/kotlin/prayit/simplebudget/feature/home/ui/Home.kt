package prayit.simplebudget.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import prayit.simplebudget.core.components.navigation.BaseScreen
import prayit.simplebudget.core.components.navigation.SnackbarMessage
import prayit.simplebudget.core.components.theme.LocalAppSpacing
import prayit.simplebudget.core.components.theme.MParafiaTheme
import prayit.simplebudget.core.utils.DeviceClass
import prayit.simplebudget.core.utils.Month
import prayit.simplebudget.core.utils.PhonePreviews
import prayit.simplebudget.core.utils.TabletPreviews
import prayit.simplebudget.feature.home.state.ExpenseItem
import prayit.simplebudget.feature.home.state.FinancialTag
import prayit.simplebudget.feature.home.state.HomeAction
import prayit.simplebudget.feature.home.state.HomeState
import prayit.simplebudget.feature.home.state.HomeViewModel
import simplebudget.core.resources.generated.resources.Res
import simplebudget.core.resources.generated.resources.home_dialog_cancel
import simplebudget.core.resources.generated.resources.home_dialog_ok
import kotlin.time.Instant

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    deviceClass: DeviceClass = DeviceClass.PhonePortrait,
    onBack: () -> Unit = {},
    onExpenseClick: (id: String) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onSnackbarMessage: (SnackbarMessage) -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshNotificationBanner()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            onSnackbarMessage(message)
        }
    }

    HomeContent(
        state = state,
        deviceClass = deviceClass,
        action = viewModel.action.copy(
            onExpenseClick = onExpenseClick,
            onOpenSettings = onOpenSettings,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeState = HomeState.Content(),
    deviceClass: DeviceClass = DeviceClass.PhonePortrait,
    action: HomeAction = HomeAction(),
) {
    val content = state as? HomeState.Content ?: return
    var showDatePicker: Boolean by remember { mutableStateOf(false) }

    if (content.showAddSheet) {
        AddExpenseSheet(
            title = content.title,
            amount = content.amount,
            selectedTag = content.selectedTag,
            selectedDate = content.selectedDate,
            onTitleChanged = action.onTitleChanged,
            onAmountChanged = action.onAmountChanged,
            onTagSelected = action.onTagSelected,
            onConfirmAdd = action.onConfirmAdd,
            onDismiss = action.onAddClick,
            onDatePickerRequested = { showDatePicker = true },
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = content.selectedDate.atStartOfDayIn(TimeZone.UTC)
                .toEpochMilliseconds(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val instant = Instant.fromEpochMilliseconds(millis)
                        val date = instant.toLocalDateTime(TimeZone.UTC).date
                        action.onDateSelected(date)
                        showDatePicker = false
                    }
                }) {
                    Text(stringResource(Res.string.home_dialog_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(Res.string.home_dialog_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val spacing = LocalAppSpacing.current

    BaseScreen(
        deviceClass = deviceClass,
        items = emptyList(),
    ) { modifier ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(spacing.md),
        ) {
            TotalsRow(
                totalSpent = content.totalSpent,
                previousMonthTotal = content.previousMonthTotal,
            )

            if (content.exportError != null) {
                ExportErrorBanner(
                    message = content.exportError,
                    onDismiss = action.onExportErrorDismiss,
                )
            }

            if (content.showNotificationBanner) {
                NotificationCaptureBanner(
                    onOpenSettings = action.onOpenNotificationSettings,
                    onDismiss = action.onNotificationBannerDismiss,
                )
            }

            val listState = rememberLazyListState()

            LaunchedEffect(content.items.size) {
                if (content.items.isNotEmpty()) {
                    listState.animateScrollToItem(0)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(content.items, key = { it.id }) { item ->
                    ExpenseItemRow(
                        item = item,
                        onClick = { action.onExpenseClick(item.id) },
                    )
                }
            }

            MonthBar(
                month = content.currentMonth,
                year = content.currentYear,
                deviceClass = deviceClass,
                onPreviousMonth = action.onPreviousMonth,
                onNextMonth = action.onNextMonth,
                onAddClick = action.onAddClick,
                onExportMonth = action.onExportMonth,
                onExportMonthXlsx = action.onExportMonthXlsx,
                onExportHistory = action.onExportHistory,
                onOpenSettings = action.onOpenSettings,
            )
        }
    }
}

@PhonePreviews
@Composable
fun HomeContentPreview() {
    MParafiaTheme {
        HomeContent(
            state = HomeState.Content(
                currentMonth = Month.January,
                currentYear = 2026,
                totalSpent = 1234.56,
                previousMonthTotal = 1178.32,
                items = listOf(
                    ExpenseItem(
                        id = "1",
                        title = "Groceries",
                        amount = 45.99,
                        date = kotlinx.datetime.LocalDate(2026, 1, 3),
                        tag = FinancialTag.Groceries,
                    ),
                    ExpenseItem(
                        id = "2",
                        title = "Electric bill",
                        amount = 120.00,
                        date = kotlinx.datetime.LocalDate(2026, 1, 1),
                        tag = FinancialTag.Bills,
                    ),
                ),
            ),
        )
    }
}

@TabletPreviews
@Composable
fun HomeContentTabletPreview() {
    MParafiaTheme {
        HomeContent(
            state = HomeState.Content(
                currentMonth = Month.January,
                currentYear = 2026,
                totalSpent = 1234.56,
                previousMonthTotal = 1178.32,
                items = listOf(
                    ExpenseItem(
                        id = "1",
                        title = "Groceries",
                        amount = 45.99,
                        date = kotlinx.datetime.LocalDate(2026, 1, 3),
                        tag = FinancialTag.Groceries,
                    ),
                    ExpenseItem(
                        id = "2",
                        title = "Electric bill",
                        amount = 120.00,
                        date = kotlinx.datetime.LocalDate(2026, 1, 1),
                        tag = FinancialTag.Bills,
                    ),
                ),
            ),
            deviceClass = DeviceClass.TabletPortrait,
        )
    }
}
