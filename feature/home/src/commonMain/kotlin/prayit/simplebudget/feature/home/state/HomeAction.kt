package prayit.simplebudget.feature.home.state

import kotlinx.datetime.LocalDate

data class HomeAction(
    val onPreviousMonth: () -> Unit = {},
    val onNextMonth: () -> Unit = {},
    val onAddClick: () -> Unit = {},
    val onExportMonth: () -> Unit = {},
    val onExportMonthXlsx: () -> Unit = {},
    val onExportHistory: () -> Unit = {},
    val onTitleChanged: (String) -> Unit = {},
    val onAmountChanged: (String) -> Unit = {},
    val onTagSelected: (FinancialTag) -> Unit = {},
    val onDateSelected: (LocalDate) -> Unit = {},
    val onConfirmAdd: () -> Unit = {},
    val onExpenseClick: (id: String) -> Unit = {},
    val onExportErrorDismiss: () -> Unit = {},
    val onNotificationBannerDismiss: () -> Unit = {},
    val onOpenNotificationSettings: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
)
