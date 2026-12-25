package com.naveenapps.expensemanager.feature.transaction.create

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAccountUiModelUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.CreateRecurringTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.FindRecurringTransactionByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.PlanRecurringTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.FormatAmountInCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.GetCurrentExchangeRateUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.SuggestedRate
import com.naveenapps.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.DeleteTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.FindTransactionByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetFrequentTransactionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetPayeeSuggestionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.PayeeSuggestions
import com.naveenapps.expensemanager.core.domain.usecase.transaction.UpdateTransactionUseCase
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.ExchangeRateSource
import com.naveenapps.expensemanager.core.model.FrequentTransaction
import com.naveenapps.expensemanager.core.model.RateLookup
import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.toAccountUiModel
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerArgsNames
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.BudgetAlertTrigger
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.SharedReceipt
import com.naveenapps.expensemanager.core.repository.SharedReceiptRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import com.naveenapps.expensemanager.core.testing.FAKE_EXPENSE_TRANSACTION
import com.naveenapps.expensemanager.feature.transaction.create.receipt.ReceiptTextReader
import com.naveenapps.expensemanager.feature.transaction.resources.Res
import com.naveenapps.expensemanager.feature.transaction.resources.receipt_amount_not_found
import com.naveenapps.expensemanager.feature.transaction.resources.receipt_scanner_preparing
import com.naveenapps.expensemanager.feature.transaction.resources.receipt_scanner_unavailable
import com.naveenapps.expensemanager.feature.transaction.resources.select_different_account
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.clearInvocations
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionCreateViewModelTest : BaseCoroutineTest() {

    private val getCurrencyUseCase: GetCurrencyUseCase = mock()
    private val getAllAccountsUseCase: GetAllAccountsUseCase = mock()
    private val getAllCategoryUseCase: GetAllCategoryUseCase = mock()
    private val getDefaultCurrencyUseCase: GetDefaultCurrencyUseCase = mock()
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase = mock()
    private val findTransactionByIdUseCase: FindTransactionByIdUseCase = mock()
    private val addTransactionUseCase: AddTransactionUseCase = mock()
    private val updateTransactionUseCase: UpdateTransactionUseCase = mock()
    private val deleteTransactionUseCase: DeleteTransactionUseCase = mock()
    private val settingsRepository: SettingsRepository = mock()
    private val imageStorageRepository: ImageStorageRepository = mock()
    private val appComposeNavigator: AppComposeNavigator = mock()
    private val numberFormatRepository: NumberFormatRepository = mock()
    private val feedbackRepository: FeedbackRepository = mock()
    private val analyticsRepository: AnalyticsRepository = mock()
    private val budgetAlertTrigger: BudgetAlertTrigger = mock()
    private val createRecurringTransactionUseCase: CreateRecurringTransactionUseCase = mock()
    private val getAccountUiModelUseCase: GetAccountUiModelUseCase = mock()
    private val formatAmountInCurrencyUseCase: FormatAmountInCurrencyUseCase = mock()
    private val getCurrentExchangeRateUseCase: GetCurrentExchangeRateUseCase = mock()
    private val findRecurringTransactionByIdUseCase: FindRecurringTransactionByIdUseCase = mock()
    private val getFrequentTransactionsUseCase: GetFrequentTransactionsUseCase = mock()
    private val planRecurringTransactionUseCase: PlanRecurringTransactionUseCase = mock()
    private val sharedReceiptRepository: SharedReceiptRepository = mock()
    private val receiptTextReader: ReceiptTextReader = mock()
    private val getPayeeSuggestionsUseCase: GetPayeeSuggestionsUseCase = mock()

    private lateinit var viewModel: TransactionCreateViewModel

    private val fakeCurrency = Currency(symbol = "$", name = "USD")

    private val fakeFromAccount = AccountUiModel(
        id = "from-account-id",
        name = "Checking",
        storedIcon = StoredIcon(name = "ic_wallet", backgroundColor = "#000000"),
        amount = Amount(1000.0),
        amountTone = AmountTone.POSITIVE,
        currencyCode = "USD",
    )

    private val fakeToAccount = AccountUiModel(
        id = "to-account-id",
        name = "Savings",
        storedIcon = StoredIcon(name = "ic_wallet", backgroundColor = "#000000"),
        amount = Amount(500.0),
        amountTone = AmountTone.POSITIVE,
        currencyCode = "USD",
    )

    private val fakeCategory = Category(
        id = "category-id",
        name = "Food",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(name = "ic_food", backgroundColor = "#FF0000"),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
    )

    override fun onCreate() {
        super.onCreate()

        whenever(getDefaultCurrencyUseCase.invoke()).thenReturn(fakeCurrency)
        whenever(numberFormatRepository.formatForEditing(0.0)).thenReturn("0.00")
        whenever(getCurrencyUseCase.invoke()).thenReturn(flowOf(fakeCurrency))
        whenever(getAllAccountsUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(getAllCategoryUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(settingsRepository.getDefaultAccount()).thenReturn(flowOf(null))
        whenever(settingsRepository.getDefaultIncomeCategory()).thenReturn(flowOf(null))
        whenever(settingsRepository.getDefaultExpenseCategory()).thenReturn(flowOf(null))
        whenever(settingsRepository.isAutoOpenCalculator()).thenReturn(flowOf(true))
        whenever(feedbackRepository.getTransactionCreatedCount()).thenReturn(flowOf(1))
        whenever(feedbackRepository.shouldShowFeedbackDialog()).thenReturn(flowOf(false))
        whenever(getFormattedAmountUseCase.invoke(any<Double>(), any<Currency>())).thenReturn(Amount(0.0))
        whenever(getFrequentTransactionsUseCase.invoke(any())).thenReturn(flowOf(emptyList()))

        runBlocking {
            whenever(getPayeeSuggestionsUseCase.invoke(any(), anyOrNull())).thenReturn(PayeeSuggestions())
            whenever(formatAmountInCurrencyUseCase.currencyFor(any()))
                .thenReturn(Currency("$", "US Dollar", code = "USD"))
            whenever(getAccountUiModelUseCase.invoke(any())).thenAnswer { invocation ->
                invocation.getArgument<Account>(0).toAccountUiModel(Amount(0.0))
            }
        }

        viewModel = createViewModel()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = TransactionCreateViewModel(
        savedStateHandle = savedStateHandle,
        getCurrencyUseCase = getCurrencyUseCase,
        getAllAccountsUseCase = getAllAccountsUseCase,
        getAllCategoryUseCase = getAllCategoryUseCase,
        getDefaultCurrencyUseCase = getDefaultCurrencyUseCase,
        getFormattedAmountUseCase = getFormattedAmountUseCase,
        findTransactionByIdUseCase = findTransactionByIdUseCase,
        addTransactionUseCase = addTransactionUseCase,
        updateTransactionUseCase = updateTransactionUseCase,
        deleteTransactionUseCase = deleteTransactionUseCase,
        settingsRepository = settingsRepository,
        imageStorageRepository = imageStorageRepository,
        appComposeNavigator = appComposeNavigator,
        numberFormatRepository = numberFormatRepository,
        feedbackRepository = feedbackRepository,
        analyticsRepository = analyticsRepository,
        budgetAlertTrigger = budgetAlertTrigger,
        createRecurringTransactionUseCase = createRecurringTransactionUseCase,
        getAccountUiModelUseCase = getAccountUiModelUseCase,
        formatAmountInCurrencyUseCase = formatAmountInCurrencyUseCase,
        getCurrentExchangeRateUseCase = getCurrentExchangeRateUseCase,
        findRecurringTransactionByIdUseCase = findRecurringTransactionByIdUseCase,
        getFrequentTransactionsUseCase = getFrequentTransactionsUseCase,
        planRecurringTransactionUseCase = planRecurringTransactionUseCase,
        sharedReceiptRepository = sharedReceiptRepository,
        receiptTextReader = receiptTextReader,
        getPayeeSuggestionsUseCase = getPayeeSuggestionsUseCase,
    )

    // region helpers

    private fun buildState(
        notes: String = "Test notes",
        dateTime: Instant = Clock.System.now(),
        transactionType: TransactionType = TransactionType.EXPENSE,
        selectedCategory: Category = fakeCategory,
        selectedFromAccount: AccountUiModel = fakeFromAccount,
        selectedToAccount: AccountUiModel = fakeToAccount,
        exchangeRate: ExchangeRateInputState? = null,
    ) = TransactionCreateState(
        amount = TextFieldValue(value = "100.00", valueError = false, onValueChange = null),
        notes = TextFieldValue(value = notes, valueError = false, onValueChange = null),
        dateTime = dateTime,
        transactionType = transactionType,
        currency = fakeCurrency,
        selectedCategory = selectedCategory,
        selectedFromAccount = selectedFromAccount,
        selectedToAccount = selectedToAccount,
        accounts = emptyList(),
        categories = emptyList(),
        accountSelection = AccountSelection.FROM_ACCOUNT,
        showDeleteDialog = false,
        showDeleteButton = false,
        showNumberPad = false,
        showCategorySelection = false,
        showAccountSelection = false,
        showDateSelection = false,
        showTimeSelection = false,
        exchangeRate = exchangeRate,
    )

    private fun setEditingTransaction(transaction: Transaction) {
        val field = TransactionCreateViewModel::class.java.getDeclaredField("editingTransaction")
        field.isAccessible = true
        field.set(viewModel, transaction)
    }

    // endregion

    // region toAccountId

    @Test
    fun `expense transaction sets toAccountId to null`() {
        val result = viewModel.buildTransactionFromState(
            buildState(transactionType = TransactionType.EXPENSE),
            amountValue = 100.0,
        )

        assertThat(result.toAccountId).isNull()
    }

    @Test
    fun `income transaction sets toAccountId to null`() {
        val result = viewModel.buildTransactionFromState(
            buildState(transactionType = TransactionType.INCOME),
            amountValue = 100.0,
        )

        assertThat(result.toAccountId).isNull()
    }

    @Test
    fun `transfer transaction sets toAccountId to the to-account id`() {
        val result = viewModel.buildTransactionFromState(
            buildState(
                transactionType = TransactionType.TRANSFER,
                selectedToAccount = fakeToAccount,
            ),
            amountValue = 100.0,
        )

        assertThat(result.toAccountId).isEqualTo(fakeToAccount.id)
    }

    // endregion

    // region id (create vs edit mode)

    @Test
    fun `create mode generates a non-blank id`() {
        val result = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)

        assertThat(result.id).isNotEmpty()
    }

    @Test
    fun `create mode generates a unique id on each call`() {
        val first = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)
        val second = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)

        assertThat(first.id).isNotEqualTo(second.id)
    }

    @Test
    fun `edit mode reuses the existing transaction id`() {
        setEditingTransaction(FAKE_EXPENSE_TRANSACTION.copy(id = "existing-id-123"))

        val result = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)

        assertThat(result.id).isEqualTo("existing-id-123")
    }

    // endregion

    // region field mapping

    @Test
    fun `maps notes from state`() {
        val result = viewModel.buildTransactionFromState(
            buildState(notes = "Dinner at restaurant"),
            amountValue = 100.0,
        )

        assertThat(result.notes).isEqualTo("Dinner at restaurant")
    }

    @Test
    fun `maps categoryId from the selected category`() {
        val result = viewModel.buildTransactionFromState(
            buildState(selectedCategory = fakeCategory),
            amountValue = 100.0,
        )

        assertThat(result.categoryId).isEqualTo(fakeCategory.id)
    }

    @Test
    fun `maps fromAccountId from the selected from-account`() {
        val result = viewModel.buildTransactionFromState(
            buildState(selectedFromAccount = fakeFromAccount),
            amountValue = 100.0,
        )

        assertThat(result.fromAccountId).isEqualTo(fakeFromAccount.id)
    }

    @Test
    fun `maps transaction type from state`() {
        TransactionType.entries.forEach { type ->
            val result = viewModel.buildTransactionFromState(
                buildState(transactionType = type),
                amountValue = 100.0,
            )

            assertThat(result.type).isEqualTo(type)
        }
    }

    @Test
    fun `maps amount from the amountValue parameter`() {
        val result = viewModel.buildTransactionFromState(buildState(), amountValue = 250.75)

        assertThat(result.amount.amount).isEqualTo(250.75)
    }

    @Test
    fun `maps state dateTime as createdOn`() {
        val fixedDate = Instant.fromEpochMilliseconds(1_000_000_000L)

        val result = viewModel.buildTransactionFromState(
            buildState(dateTime = fixedDate),
            amountValue = 100.0,
        )

        assertThat(result.createdOn).isEqualTo(fixedDate)
    }

    @Test
    fun `sets updatedOn to the current time`() {
        val before = System.currentTimeMillis()
        val result = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)
        val after = System.currentTimeMillis()

        assertThat(result.updatedOn.toEpochMilliseconds()).isAtLeast(before)
        assertThat(result.updatedOn.toEpochMilliseconds()).isAtMost(after)
    }

    @Test
    fun `sets imagePath to empty string`() {
        val result = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)

        assertThat(result.imagePath).isEmpty()
    }

    // endregion

    // region number pad

    @Test
    fun `new transaction opens straight on the number pad`() = runTest {
        advanceUntilIdle()

        assertThat(viewModel.state.value.showNumberPad).isTrue()
    }

    @Test
    fun `repeat passed by the caller is pre-selected and not an unsaved change`() {
        val viewModel = createViewModel(
            SavedStateHandle(mapOf(ExpenseManagerArgsNames.REPEAT to RecurringFrequency.MONTHLY.name)),
        )

        assertThat(viewModel.state.value.repeat).isEqualTo(RecurringFrequency.MONTHLY)
        assertThat(viewModel.hasUnsavedChanges()).isFalse()

        viewModel.processAction(TransactionCreateAction.SelectRepeat(RecurringFrequency.WEEKLY))
        assertThat(viewModel.hasUnsavedChanges()).isTrue()
    }

    @Test
    fun `repeat passed by the caller is ignored when editing`() {
        val viewModel = createViewModel(
            SavedStateHandle(
                mapOf(
                    ExpenseManagerArgsNames.ID to "existing",
                    ExpenseManagerArgsNames.REPEAT to RecurringFrequency.MONTHLY.name,
                ),
            ),
        )

        assertThat(viewModel.state.value.repeat).isNull()
    }

    @Test
    fun `new transaction stays on the form when auto-open calculator is disabled`() = runTest {
        whenever(settingsRepository.isAutoOpenCalculator()).thenReturn(flowOf(false))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertThat(viewModel.state.value.showNumberPad).isFalse()
    }

    @Test
    fun `opening the number pad pre-fills the current amount`() {
        whenever(numberFormatRepository.parseToDouble("42.5")).thenReturn(42.5)
        whenever(numberFormatRepository.parseToDouble("0.00")).thenReturn(0.0)
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue(null))
        viewModel.state.value.amount.onValueChange?.invoke("42.5")

        viewModel.processAction(TransactionCreateAction.ShowNumberPad)

        assertThat(viewModel.state.value.showNumberPad).isTrue()
        assertThat(viewModel.state.value.numberPadInitialAmount).isEqualTo(42.5)
    }

    @Test
    fun `dismissing the number pad without a value closes it`() {
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue(null))

        assertThat(viewModel.state.value.showNumberPad).isFalse()
    }

    // endregion

    // region account / category selection

    private fun account(id: String) = Account(
        id = id,
        name = id,
        type = AccountType.REGULAR,
        storedIcon = StoredIcon(name = "ic_wallet", backgroundColor = "#000000"),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        currencyCode = "USD",
    )

    private fun category(id: String) = fakeCategory.copy(id = id, name = id)

    @Test
    fun `transfer defaults the to-account to a different account`() = runTest {
        whenever(getAllAccountsUseCase.invoke()).thenReturn(flowOf(listOf(account("a"), account("b"))))
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.ChangeTransactionType(TransactionType.TRANSFER))

        assertThat(viewModel.state.value.selectedFromAccount.id).isEqualTo("a")
        assertThat(viewModel.state.value.selectedToAccount.id).isEqualTo("b")
    }

    @Test
    fun `account list update keeps the user's selection`() = runTest {
        val accounts = MutableStateFlow(listOf(account("a"), account("b")))
        whenever(getAllAccountsUseCase.invoke()).thenReturn(accounts)
        viewModel = createViewModel()
        advanceUntilIdle()

        val chosen = viewModel.state.value.accounts.first { it.id == "b" }
        viewModel.processAction(TransactionCreateAction.ShowAccountSelection(AccountSelection.FROM_ACCOUNT))
        viewModel.processAction(TransactionCreateAction.SelectAccount(chosen))
        // e.g. a balance changed somewhere — same ids, new emission
        accounts.value = listOf(account("a"), account("b").copy(amount = 10.0))
        advanceUntilIdle()

        assertThat(viewModel.state.value.selectedFromAccount.id).isEqualTo("b")
    }

    @Test
    fun `newly created account is selected for the side being picked`() = runTest {
        val accounts = MutableStateFlow(listOf(account("a"), account("b")))
        whenever(getAllAccountsUseCase.invoke()).thenReturn(accounts)
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.ShowAccountSelection(AccountSelection.TO_ACCOUNT))
        accounts.value = listOf(account("a"), account("b"), account("new"))
        advanceUntilIdle()

        assertThat(viewModel.state.value.selectedToAccount.id).isEqualTo("new")
        assertThat(viewModel.state.value.selectedFromAccount.id).isEqualTo("a")
    }

    @Test
    fun `category list update keeps the selection and selects a newly created category`() = runTest {
        val categories = MutableStateFlow(listOf(category("c1"), category("c2")))
        whenever(getAllCategoryUseCase.invoke()).thenReturn(categories)
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.SelectCategory(category("c2")))
        categories.value = listOf(category("c1"), category("c2").copy(name = "renamed"))
        advanceUntilIdle()
        assertThat(viewModel.state.value.selectedCategory.id).isEqualTo("c2")

        categories.value = categories.value + category("c3")
        advanceUntilIdle()
        assertThat(viewModel.state.value.selectedCategory.id).isEqualTo("c3")
    }

    @Test
    fun `saving a transfer between the same account shows an error`() = runTest {
        whenever(getAllAccountsUseCase.invoke()).thenReturn(flowOf(listOf(account("only"))))
        whenever(numberFormatRepository.parseToDouble("50")).thenReturn(50.0)
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.event.test {
            viewModel.processAction(TransactionCreateAction.SetNumberPadValue("50"))
            viewModel.processAction(TransactionCreateAction.ChangeTransactionType(TransactionType.TRANSFER))
            viewModel.processAction(TransactionCreateAction.Save)

            assertThat(awaitItem()).isEqualTo(
                TransactionCreateEvent.ShowMessage(Res.string.select_different_account),
            )
        }
    }

    // endregion

    // region discard changes

    @Test
    fun `closing an untouched new transaction leaves without asking`() {
        viewModel.processAction(TransactionCreateAction.ClosePage)

        assertThat(viewModel.state.value.showDiscardDialog).isFalse()
        verify(appComposeNavigator).popBackStack()
    }

    @Test
    fun `closing a new transaction with an amount asks before discarding`() {
        whenever(numberFormatRepository.parseToDouble("25")).thenReturn(25.0)
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue("25"))

        viewModel.processAction(TransactionCreateAction.ClosePage)

        assertThat(viewModel.state.value.showDiscardDialog).isTrue()
        verify(appComposeNavigator, never()).popBackStack()
    }

    @Test
    fun `keep editing hides the dialog and stays on the page`() {
        whenever(numberFormatRepository.parseToDouble("25")).thenReturn(25.0)
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue("25"))
        viewModel.processAction(TransactionCreateAction.ClosePage)

        viewModel.processAction(TransactionCreateAction.DismissDiscardDialog)

        assertThat(viewModel.state.value.showDiscardDialog).isFalse()
        verify(appComposeNavigator, never()).popBackStack()
    }

    @Test
    fun `confirming discard leaves the page`() {
        whenever(numberFormatRepository.parseToDouble("25")).thenReturn(25.0)
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue("25"))
        viewModel.processAction(TransactionCreateAction.ClosePage)

        viewModel.processAction(TransactionCreateAction.ConfirmDiscard)

        assertThat(viewModel.state.value.showDiscardDialog).isFalse()
        verify(appComposeNavigator).popBackStack()
    }

    @Test
    fun `new transaction with only notes counts as unsaved`() {
        assertThat(viewModel.hasUnsavedChanges(buildState(notes = "lunch").copy(amount = zeroAmount()))).isTrue()
        assertThat(viewModel.hasUnsavedChanges(buildState(notes = "").copy(amount = zeroAmount()))).isFalse()
    }

    private fun zeroAmount() = TextFieldValue(value = "0.00", valueError = false, onValueChange = null)

    private fun editingState(original: Transaction) = buildState(
        notes = original.notes,
        dateTime = original.createdOn,
        transactionType = original.type,
        selectedCategory = fakeCategory.copy(id = original.category.id),
        selectedFromAccount = fakeFromAccount.copy(id = original.fromAccount.id),
    )

    @Test
    fun `editing with nothing changed is not unsaved`() {
        val original = FAKE_EXPENSE_TRANSACTION.copy(amount = Amount(100.0))
        whenever(numberFormatRepository.formatForEditing(100.0)).thenReturn("100.00")
        whenever(numberFormatRepository.parseToDouble("100.00")).thenReturn(100.0)
        setEditingTransaction(original)

        assertThat(viewModel.hasUnsavedChanges(editingState(original))).isFalse()
    }

    @Test
    fun `editing notes or amount counts as unsaved`() {
        val original = FAKE_EXPENSE_TRANSACTION.copy(amount = Amount(100.0))
        whenever(numberFormatRepository.formatForEditing(100.0)).thenReturn("100.00")
        whenever(numberFormatRepository.parseToDouble("100.00")).thenReturn(100.0)
        whenever(numberFormatRepository.parseToDouble("120.00")).thenReturn(120.0)
        setEditingTransaction(original)

        val changedNotes = editingState(original).copy(notes = zeroAmount().copy(value = "changed"))
        assertThat(viewModel.hasUnsavedChanges(changedNotes)).isTrue()
        assertThat(
            viewModel.hasUnsavedChanges(editingState(original).copy(amount = zeroAmount().copy(value = "120.00"))),
        ).isTrue()
    }

    // endregion

    // region currencies & rate snapshot

    @Test
    fun `expense keeps a single currency and no rate`() {
        val result = viewModel.buildTransactionFromState(buildState(), amountValue = 100.0)

        assertThat(result.fromCurrencyCode).isEqualTo("USD")
        assertThat(result.toCurrencyCode).isEqualTo("USD")
        assertThat(result.rateSnapshot).isNull()
    }

    @Test
    fun `a new cross currency transfer keeps the whole rate and never repeats`() = runTest {
        whenever(getAllAccountsUseCase.invoke()).thenReturn(
            flowOf(listOf(account("syp").copy(currencyCode = "SYP"), account("usd").copy(currencyCode = "USD"))),
        )
        whenever(getCurrentExchangeRateUseCase.invoke(any(), any(), any())).thenReturn(
            SuggestedRate.Suggested(RateLookup.Available(rate = 0.00714, source = ExchangeRateSource.STATIC)),
        )
        whenever(formatAmountInCurrencyUseCase.invoke(any(), any())).thenReturn(Amount(0.0, "$0"))
        whenever(numberFormatRepository.parseToDouble(any())).thenAnswer { it.getArgument<String>(0).toDoubleOrNull() }
        whenever(addTransactionUseCase.invoke(any())).thenReturn(Resource.Success(true))
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.SetNumberPadValue("1500"))
        viewModel.processAction(TransactionCreateAction.SelectRepeat(RecurringFrequency.MONTHLY))
        viewModel.processAction(TransactionCreateAction.ChangeTransactionType(TransactionType.TRANSFER))
        advanceUntilIdle()
        assertThat(viewModel.state.value.exchangeRate?.rateText).isEqualTo("0.00714")

        viewModel.processAction(TransactionCreateAction.Save)
        advanceUntilIdle()

        val saved = argumentCaptor<Transaction>()
        verify(addTransactionUseCase).invoke(saved.capture())
        assertThat(saved.firstValue.rateSnapshot?.rate).isEqualTo(0.00714)
        assertThat(saved.firstValue.rateSnapshot?.source).isEqualTo(ExchangeRateSource.STATIC)
        verify(createRecurringTransactionUseCase, never()).invoke(any(), any(), any())
        // Counted as a new transaction, not as an edit.
        verify(feedbackRepository).setTransactionCreated(true)
    }

    @Test
    fun `cross currency transfer keeping the fetched rate stores a fetched snapshot`() {
        whenever(numberFormatRepository.parseToDouble("137.5")).thenReturn(137.5)
        val result = viewModel.buildTransactionFromState(
            buildState(
                transactionType = TransactionType.TRANSFER,
                selectedToAccount = fakeToAccount.copy(currencyCode = "SYP"),
                exchangeRate = ExchangeRateInputState(
                    baseCode = "USD",
                    quoteCode = "SYP",
                    rateText = "137.5",
                    source = ExchangeRateSource.FETCHED,
                    provider = "BUY_SELL_QUOTES",
                    fetchedAt = 42L,
                    fetchedRate = 137.5,
                    suggestedSource = ExchangeRateSource.FETCHED,
                ),
            ),
            amountValue = 100.0,
        )

        assertThat(result.toCurrencyCode).isEqualTo("SYP")
        val snapshot = result.rateSnapshot!!
        assertThat(snapshot.source).isEqualTo(ExchangeRateSource.FETCHED)
        assertThat(snapshot.provider).isEqualTo("BUY_SELL_QUOTES")
        assertThat(snapshot.capturedAt).isEqualTo(42L)
        assertThat(snapshot.rate).isEqualTo(137.5)
    }

    @Test
    fun `cross currency transfer keeping the fixed rate stores a static snapshot`() {
        whenever(numberFormatRepository.parseToDouble("138")).thenReturn(138.0)
        val result = viewModel.buildTransactionFromState(
            buildState(
                transactionType = TransactionType.TRANSFER,
                selectedToAccount = fakeToAccount.copy(currencyCode = "SYP"),
                exchangeRate = ExchangeRateInputState(
                    baseCode = "USD",
                    quoteCode = "SYP",
                    rateText = "138",
                    source = ExchangeRateSource.STATIC,
                    fetchedRate = 138.0,
                    suggestedSource = ExchangeRateSource.STATIC,
                ),
            ),
            amountValue = 100.0,
        )

        val snapshot = result.rateSnapshot!!
        assertThat(snapshot.source).isEqualTo(ExchangeRateSource.STATIC)
        assertThat(snapshot.provider).isNull()
        assertThat(snapshot.rate).isEqualTo(138.0)
    }

    @Test
    fun `overriding the fetched rate stores a user snapshot of the same shape`() {
        whenever(numberFormatRepository.parseToDouble("140")).thenReturn(140.0)
        val result = viewModel.buildTransactionFromState(
            buildState(
                transactionType = TransactionType.TRANSFER,
                selectedToAccount = fakeToAccount.copy(currencyCode = "SYP"),
                exchangeRate = ExchangeRateInputState(
                    baseCode = "USD",
                    quoteCode = "SYP",
                    rateText = "140",
                    source = ExchangeRateSource.USER,
                    provider = "BUY_SELL_QUOTES",
                    fetchedAt = 42L,
                    fetchedRate = 137.5,
                ),
            ),
            amountValue = 100.0,
        )

        val snapshot = result.rateSnapshot!!
        assertThat(snapshot.source).isEqualTo(ExchangeRateSource.USER)
        assertThat(snapshot.provider).isNull()
        assertThat(snapshot.baseCode).isEqualTo("USD")
        assertThat(snapshot.quoteCode).isEqualTo("SYP")
        assertThat(snapshot.rate).isEqualTo(140.0)
    }

    // endregion

    // region quick picks

    @Test
    fun `frequent entries become quick picks and a tap fills the form`() = runTest {
        whenever(getAllAccountsUseCase.invoke()).thenReturn(flowOf(listOf(account("cash"), account("card"))))
        whenever(getAllCategoryUseCase.invoke()).thenReturn(flowOf(listOf(category("food"))))
        whenever(getFrequentTransactionsUseCase.invoke(any())).thenReturn(
            flowOf(
                listOf(
                    FrequentTransaction(TransactionType.EXPENSE, "food", "card", 20.0, "Tea", useCount = 4),
                    // Its category was deleted, so it can't be offered.
                    FrequentTransaction(TransactionType.EXPENSE, "gone", "cash", 5.0, "", useCount = 2),
                ),
            ),
        )
        whenever(numberFormatRepository.formatForEditing(20.0)).thenReturn("20.00")
        viewModel = createViewModel()
        advanceUntilIdle()

        val picks = viewModel.state.value.quickPicks
        assertThat(picks.map { it.notes }).containsExactly("Tea")

        viewModel.processAction(TransactionCreateAction.ApplyQuickPick(picks.single()))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.amount.value).isEqualTo("20.00")
        assertThat(state.amount.valueError).isFalse()
        assertThat(state.notes.value).isEqualTo("Tea")
        assertThat(state.selectedCategory.id).isEqualTo("food")
        assertThat(state.selectedFromAccount.id).isEqualTo("card")
        assertThat(state.transactionType).isEqualTo(TransactionType.EXPENSE)
        assertThat(state.showNumberPad).isFalse()
        verify(analyticsRepository).logEvent(eq(AnalyticsEvents.QUICK_PICK_USED), any())
    }

    @Test
    fun `editing a transaction offers no quick picks`() {
        // onCreate already built a new-transaction view model, which does load quick picks.
        clearInvocations(getFrequentTransactionsUseCase)

        createViewModel(SavedStateHandle(mapOf(ExpenseManagerArgsNames.ID to "existing")))

        verify(getFrequentTransactionsUseCase, never()).invoke(any())
    }

    // endregion

    // region planned recurring

    private fun daysFromNow(days: Int) = Instant.fromEpochMilliseconds(System.currentTimeMillis() + days * 86_400_000L)

    @Test
    fun `a repeating entry dated on a later day is planned, not logged`() = runTest {
        whenever(numberFormatRepository.parseToDouble("1500")).thenReturn(1500.0)
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue("1500"))
        viewModel.processAction(TransactionCreateAction.SelectDate(daysFromNow(3)))
        viewModel.processAction(TransactionCreateAction.SelectRepeat(RecurringFrequency.MONTHLY))

        viewModel.processAction(TransactionCreateAction.Save)
        advanceUntilIdle()

        verify(planRecurringTransactionUseCase).invoke(any(), eq(RecurringFrequency.MONTHLY), any())
        verify(addTransactionUseCase, never()).invoke(any())
        verify(createRecurringTransactionUseCase, never()).invoke(any(), any(), any())
        verify(appComposeNavigator).popBackStack()
    }

    @Test
    fun `a repeating entry dated today is logged now as before`() = runTest {
        whenever(numberFormatRepository.parseToDouble("1500")).thenReturn(1500.0)
        whenever(addTransactionUseCase.invoke(any())).thenReturn(Resource.Success(true))
        viewModel.processAction(TransactionCreateAction.SetNumberPadValue("1500"))
        viewModel.processAction(TransactionCreateAction.SelectRepeat(RecurringFrequency.MONTHLY))

        viewModel.processAction(TransactionCreateAction.Save)
        advanceUntilIdle()

        verify(addTransactionUseCase).invoke(any())
        verify(planRecurringTransactionUseCase, never()).invoke(any(), any(), any())
    }

    // endregion

    // region receipts (shared and scanned)

    private fun sharedReceiptViewModel() = createViewModel(
        SavedStateHandle(mapOf(ExpenseManagerArgsNames.FROM_SHARE to true)),
    )

    @Test
    fun `a shared UPI message fills the form with the payee's categories and account`() = runTest {
        val shopping = category("shopping-id")
        val food = category("food-id")
        whenever(getAllAccountsUseCase.invoke()).thenReturn(flowOf(listOf(account("cash"), account("card"))))
        whenever(getAllCategoryUseCase.invoke()).thenReturn(flowOf(listOf(shopping, food)))
        whenever(sharedReceiptRepository.take()).thenReturn(
            SharedReceipt(
                text = "₹250\nPaid to\nSWIGGY\nswiggy.in@icici\n1 Nov 2026, 9:30 am",
                imageUri = null,
            ),
        )
        whenever(getPayeeSuggestionsUseCase.invoke(TransactionType.EXPENSE, "SWIGGY")).thenReturn(
            PayeeSuggestions(categoryIds = listOf("food-id", "shopping-id"), accountId = "card"),
        )
        whenever(numberFormatRepository.formatForEditing(250.0)).thenReturn("250.00")

        viewModel = sharedReceiptViewModel()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.amount.value).isEqualTo("250.00")
        assertThat(state.notes.value).isEqualTo("SWIGGY")
        assertThat(state.transactionType).isEqualTo(TransactionType.EXPENSE)
        assertThat(state.selectedCategory.id).isEqualTo("food-id")
        assertThat(state.suggestedCategories.map { it.id }).containsExactly("food-id", "shopping-id").inOrder()
        assertThat(state.selectedFromAccount.id).isEqualTo("card")
        assertThat(state.showNumberPad).isFalse()
        assertThat(state.isReadingReceipt).isFalse()
        verify(receiptTextReader, never()).read(any())
        verify(analyticsRepository).logEvent(
            AnalyticsEvents.RECEIPT_SHARED,
            mapOf(AnalyticsParams.TYPE to "text"),
        )
    }

    @Test
    fun `a scanned bill picks the account named on it over the payee's last account`() = runTest {
        val uri = "content://media/receipt/1"
        whenever(getAllAccountsUseCase.invoke()).thenReturn(
            flowOf(listOf(account("cash"), account("ICICI 4821"))),
        )
        whenever(receiptTextReader.read(uri)).thenReturn(
            "FRESH MART\nDate: 05/11/2026 18:42\nGrand Total 106.05\nCard **** 4821",
        )
        whenever(getPayeeSuggestionsUseCase.invoke(TransactionType.EXPENSE, "FRESH MART")).thenReturn(
            PayeeSuggestions(accountId = "cash"),
        )
        whenever(numberFormatRepository.formatForEditing(106.05)).thenReturn("106.05")
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.ReceiptScanRequested)
        assertThat(viewModel.state.value.showNumberPad).isFalse()
        viewModel.processAction(TransactionCreateAction.ReceiptScanned(uri))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.amount.value).isEqualTo("106.05")
        assertThat(state.notes.value).isEqualTo("FRESH MART")
        assertThat(state.selectedFromAccount.id).isEqualTo("ICICI 4821")
        assertThat(state.suggestedCategories).isEmpty()
        verify(imageStorageRepository).saveTransactionAttachment(uri)
        verify(analyticsRepository).logEvent(eq(AnalyticsEvents.RECEIPT_SCAN_OPENED), any())
        verify(analyticsRepository).logEvent(
            AnalyticsEvents.RECEIPT_SCANNED,
            mapOf(AnalyticsParams.TYPE to "image"),
        )
    }

    @Test
    fun `a screenshot without a readable amount opens the keypad and says so`() = runTest {
        val uri = "content://media/receipt/1"
        whenever(sharedReceiptRepository.take()).thenReturn(SharedReceipt(text = null, imageUri = uri))
        whenever(receiptTextReader.read(uri)).thenReturn("Thank you for shopping")

        viewModel = sharedReceiptViewModel()

        viewModel.event.test {
            assertThat(awaitItem()).isEqualTo(
                TransactionCreateEvent.ShowMessage(Res.string.receipt_amount_not_found),
            )
        }
        advanceUntilIdle()
        assertThat(viewModel.state.value.showNumberPad).isTrue()
        assertThat(viewModel.state.value.isReadingReceipt).isFalse()
        verify(imageStorageRepository).saveTransactionAttachment(uri)
        verify(analyticsRepository).logEvent(
            AnalyticsEvents.RECEIPT_SHARED,
            mapOf(AnalyticsParams.TYPE to "image"),
        )
    }

    @Test
    fun `switching the type drops the receipt's category suggestions`() = runTest {
        whenever(getAllCategoryUseCase.invoke()).thenReturn(flowOf(listOf(category("food-id"))))
        whenever(sharedReceiptRepository.take()).thenReturn(
            SharedReceipt(text = "Paid ₹40 to Chai Point", imageUri = null),
        )
        whenever(getPayeeSuggestionsUseCase.invoke(TransactionType.EXPENSE, "Chai Point")).thenReturn(
            PayeeSuggestions(categoryIds = listOf("food-id")),
        )
        whenever(numberFormatRepository.formatForEditing(40.0)).thenReturn("40.00")
        viewModel = sharedReceiptViewModel()
        advanceUntilIdle()
        assertThat(viewModel.state.value.suggestedCategories).isNotEmpty()

        viewModel.processAction(TransactionCreateAction.ChangeTransactionType(TransactionType.INCOME))

        assertThat(viewModel.state.value.suggestedCategories).isEmpty()
    }

    @Test
    fun `the scanner failing to open says so`() = runTest {
        viewModel.event.test {
            viewModel.processAction(TransactionCreateAction.ReceiptScanFailed)

            assertThat(awaitItem()).isEqualTo(
                TransactionCreateEvent.ShowMessage(Res.string.receipt_scanner_unavailable),
            )
        }
    }

    @Test
    fun `a scanner still downloading says it will open when ready`() = runTest {
        viewModel.event.test {
            viewModel.processAction(TransactionCreateAction.ReceiptScannerPreparing)

            assertThat(awaitItem()).isEqualTo(
                TransactionCreateEvent.ShowMessage(Res.string.receipt_scanner_preparing),
            )
        }
        verify(analyticsRepository).logEvent(AnalyticsEvents.RECEIPT_SCANNER_DOWNLOAD, emptyMap())
    }

    @Test
    fun `a normal add screen never takes a shared receipt`() = runTest {
        advanceUntilIdle()

        verify(sharedReceiptRepository, never()).take()
    }

    // endregion

    // region Attachment viewer

    @Test
    fun `tapping an attachment opens it in the viewer and closing clears it`() = runTest {
        whenever(imageStorageRepository.saveTransactionAttachment(any())).thenReturn("/files/a.jpg", "/files/b.jpg")
        viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.processAction(TransactionCreateAction.AttachmentPicked("content://a"))
        viewModel.processAction(TransactionCreateAction.AttachmentPicked("content://b"))
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.ViewAttachment(1))
        assertThat(viewModel.state.value.viewingAttachmentIndex).isEqualTo(1)

        viewModel.processAction(TransactionCreateAction.CloseAttachmentViewer)
        assertThat(viewModel.state.value.viewingAttachmentIndex).isNull()
    }

    @Test
    fun `an index outside the attachments does not open the viewer`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionCreateAction.ViewAttachment(0))

        assertThat(viewModel.state.value.viewingAttachmentIndex).isNull()
    }

    // endregion
}
