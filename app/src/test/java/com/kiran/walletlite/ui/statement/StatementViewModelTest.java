package com.kiran.walletlite.ui.statement;

import com.kiran.walletlite.data.wallet.FakeWalletRepository;
import com.kiran.walletlite.domain.model.Account;
import com.kiran.walletlite.domain.model.Transaction;
import com.kiran.walletlite.domain.model.TransactionType;
import com.kiran.walletlite.domain.repository.WalletRepository;
import com.kiran.walletlite.domain.usecase.GetAccountUseCase;
import com.kiran.walletlite.domain.usecase.GetStatementUseCase;
import com.kiran.walletlite.ui.common.UiState;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.List;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class StatementViewModelTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();
    private FakeWalletRepository fakeRepository;
    private GetAccountUseCase getAccountUseCase;
    private GetStatementUseCase getStatementUseCase;
    private StatementViewModel viewModel;
    private Executor executor;
    private Clock fixedClock;

    @Before
    public void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-08-15T12:00:00Z"), java.time.ZoneOffset.UTC);
        fakeRepository = new FakeWalletRepository();
        getAccountUseCase = new GetAccountUseCase(fakeRepository);
        getStatementUseCase = new GetStatementUseCase(fakeRepository, fixedClock);
        // Use a direct executor that runs tasks immediately on the current thread
        executor = new Executor() {
            @Override
            public void execute(Runnable command) {
                command.run();
            }
        };
    }

    @Test
    public void load_success_containsHeaderAndRows() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        fakeRepository.setAccounts(List.of(
                new Account("acc_usd", "USD Checking", usd, new BigDecimal("12450.00"))
        ));
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("12450.00"),
                        now.minus(5, ChronoUnit.DAYS), "Deposit")
        ));

        viewModel = new StatementViewModel(getAccountUseCase, getStatementUseCase, executor, "acc_usd");

        // With direct executor, load completes synchronously
        UiState<StatementResult> state = viewModel.getUiState().getValue();
        assertNotNull(state);
        assertTrue(state instanceof UiState.Success);

        UiState.Success<StatementResult> success = (UiState.Success<StatementResult>) state;
        StatementResult result = success.getData();
        assertEquals("USD Checking", result.getAccountName());
        assertEquals("$12,450.00", result.getFormattedBalance());
        assertEquals(1, result.getTransactions().size());
        assertEquals("tx_1", result.getTransactions().get(0).getId());
    }

    @Test
    public void load_sgdAccountEmpty_returnsEmptyState() {
        Currency sgd = Currency.getInstance("SGD");
        Instant now = fixedClock.instant();
        fakeRepository.setAccounts(List.of(
                new Account("acc_sgd", "SGD Current", sgd, new BigDecimal("8250.00"))
        ));
        // SGD has no transactions within 30 days
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_sgd", TransactionType.DEPOSIT,
                        new BigDecimal("8250.00"), sgd, new BigDecimal("8250.00"),
                        now.minus(45, ChronoUnit.DAYS), "Old deposit")
        ));

        viewModel = new StatementViewModel(getAccountUseCase, getStatementUseCase, executor, "acc_sgd");

        UiState<StatementResult> state = viewModel.getUiState().getValue();
        assertNotNull(state);
        assertTrue(state instanceof UiState.Empty);
        assertEquals(com.kiran.walletlite.R.string.statement_empty, ((UiState.Empty<?>) state).getMessageResId());
    }

    @Test
    public void load_repositoryThrows_returnsErrorStateWithGenericMessage() {
        fakeRepository.setShouldThrow(true);
        fakeRepository.setAccounts(List.of(
                new Account("acc_usd", "USD Checking", Currency.getInstance("USD"), new BigDecimal("12450.00"))
        ));

        viewModel = new StatementViewModel(getAccountUseCase, getStatementUseCase, executor, "acc_usd");

        UiState<StatementResult> state = viewModel.getUiState().getValue();
        assertNotNull(state);
        assertTrue(state instanceof UiState.Error);
        // Generic error message, not the exception text
        assertEquals(com.kiran.walletlite.R.string.statement_error_unknown_fallback, ((UiState.Error<?>) state).getMessageResId());
    }

    @Test
    public void load_unknownAccountId_returnsErrorState() {
        fakeRepository.setAccounts(List.of());

        viewModel = new StatementViewModel(getAccountUseCase, getStatementUseCase, executor, "unknown");

        UiState<StatementResult> state = viewModel.getUiState().getValue();
        assertNotNull(state);
        assertTrue(state instanceof UiState.Error);
        assertEquals(com.kiran.walletlite.R.string.statement_error_unknown_account, ((UiState.Error<?>) state).getMessageResId());
    }

    @Test
    public void retry_afterFailure_givesSuccess() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();

        // First, set up to fail
        fakeRepository.setShouldThrow(true);
        fakeRepository.setAccounts(List.of(
                new Account("acc_usd", "USD Checking", usd, new BigDecimal("12450.00"))
        ));

        viewModel = new StatementViewModel(getAccountUseCase, getStatementUseCase, executor, "acc_usd");

        UiState<StatementResult> state = viewModel.getUiState().getValue();
        assertTrue(state instanceof UiState.Error);

        // Now fix the repository
        fakeRepository.setShouldThrow(false);
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("12450.00"),
                        now.minus(5, ChronoUnit.DAYS), "Deposit")
        ));

        // Retry
        viewModel.retry();

        state = viewModel.getUiState().getValue();
        assertNotNull(state);
        assertTrue(state instanceof UiState.Success);

        UiState.Success<StatementResult> success = (UiState.Success<StatementResult>) state;
        StatementResult result = success.getData();
        assertEquals("USD Checking", result.getAccountName());
        assertEquals(1, result.getTransactions().size());
    }

    @Test
    public void load_useCaseCalledOnceAfterConstruction() {
        Currency usd = Currency.getInstance("USD");
        Instant now = fixedClock.instant();
        fakeRepository.setAccounts(List.of(
                new Account("acc_usd", "USD Checking", usd, new BigDecimal("12450.00"))
        ));
        fakeRepository.setTransactions(List.of(
                new Transaction("tx_1", "acc_usd", TransactionType.DEPOSIT,
                        new BigDecimal("500.00"), usd, new BigDecimal("12450.00"),
                        now.minus(5, ChronoUnit.DAYS), "Deposit")
        ));

        // Create a wrapper to count calls using delegation
        final int[] callCount = {0};
        GetStatementUseCase countingUseCase = new GetStatementUseCase(fakeRepository, fixedClock) {
            @Override
            public List<Transaction> execute(String accountId) {
                callCount[0]++;
                return super.execute(accountId);
            }
        };

        viewModel = new StatementViewModel(getAccountUseCase, countingUseCase, executor, "acc_usd");

        assertEquals("GetStatementUseCase should be called exactly once on construction", 1, callCount[0]);
    }
}