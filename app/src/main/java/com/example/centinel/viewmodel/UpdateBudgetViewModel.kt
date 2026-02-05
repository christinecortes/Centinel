import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Budget
import com.example.centinel.model.Recurrence
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.centinel.validation.BudgetValidationResult
import com.example.centinel.validation.BudgetValidator
import java.time.LocalDate

class UpdateBudgetViewModel(
    private val validator: BudgetValidator,
) : ViewModel() {

    // Prefilled state
    var name by mutableStateOf("Monthly Groceries")
    var category by mutableStateOf("Grocery")
    var startDate by mutableStateOf<LocalDate?>(LocalDate.now())
    var recurrence by mutableStateOf("Monthly")
    var amount by mutableStateOf("5000")
    var note by mutableStateOf("")

    var hasSubmitted by mutableStateOf(false)
        private set

    var validationResult by mutableStateOf(BudgetValidationResult())
        private set

    fun onSaveClicked(onValid: (Budget) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validateBudget(
            name, category, startDate, recurrence, amount
        )

        if (!validationResult.isValid) return

        // Create updated Budget object (IDs are placeholders for now)
        val updatedBudget = Budget(
            budgetId = 0,
            userId = 0,
            categoryId = category.hashCode(), // temp
            name = name.trim(),
            amountLimit = amount.toBigDecimal(),
            note = note.takeIf { it.isNotBlank() },
            startDate = startDate!!,
            endDate = null,
            recurrence = recurrence!!.toRecurrence()
        )

        onValid(updatedBudget)
    }
    private fun String.toRecurrence(): Recurrence =
        when (this) {
            "Daily" -> Recurrence.DAILY
            "Weekly" -> Recurrence.WEEKLY
            "Monthly" -> Recurrence.MONTHLY
            "Quarterly" -> Recurrence.QUARTERLY
            "Yearly" -> Recurrence.YEARLY
            else -> Recurrence.MONTHLY
        }

}

