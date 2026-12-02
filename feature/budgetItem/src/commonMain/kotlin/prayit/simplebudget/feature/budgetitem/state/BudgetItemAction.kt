package prayit.simplebudget.feature.budgetitem.state

data class BudgetItemAction(
    val onBack: () -> Unit = {},
    val onTitleChanged: (String) -> Unit = {},
    val onAmountChanged: (String) -> Unit = {},
    val onTagSelected: (ExpenseTag) -> Unit = {},
    val onSaveChanges: () -> Unit = {},
    val onDeleteRequest: () -> Unit = {},
    val onDeleteDismiss: () -> Unit = {},
    val onDeleteConfirm: () -> Unit = {},
)
