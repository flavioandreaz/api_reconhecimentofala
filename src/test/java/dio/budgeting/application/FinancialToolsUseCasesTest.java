package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.input.UpdateTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionType;
import dio.budgeting.infrastructure.persistence.repository.TransactionEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class FinancialToolsUseCasesTest {

    @Autowired
    private PersistTransactionUseCase persistTransactionUseCase;

    @Autowired
    private ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;

    @Autowired
    private GetFinancialSummaryUseCase getFinancialSummaryUseCase;

    @Autowired
    private ListTransactionsByPeriodUseCase listTransactionsByPeriodUseCase;

    @Autowired
    private UpdateTransactionUseCase updateTransactionUseCase;

    @Autowired
    private DeleteTransactionUseCase deleteTransactionUseCase;

    @Autowired
    private TransactionEntityRepository transactionEntityRepository;

    @BeforeEach
    void setUp() {
        transactionEntityRepository.deleteAll();
    }

    @Test
    void shouldPersistAndConvertCentsToReaisCorrectly() {
        var created = persistTransactionUseCase.execute(new PersistTransactionInput(
                "Compra no supermercado",
                15075L,
                Category.GROCERIES,
                TransactionType.EXPENSE,
                LocalDate.of(2026, 5, 10)));

        assertThat(created.id()).isNotBlank();
        assertThat(created.description()).isEqualTo("Compra no supermercado");
        assertThat(created.category()).isEqualTo("GROCERIES");
        assertThat(created.type()).isEqualTo("EXPENSE");
        assertThat(created.occurredAt()).isEqualTo(LocalDate.of(2026, 5, 10));
        assertThat(created.value()).isEqualTo(150.75);
    }

    @Test
    void shouldCalculateFinancialSummaryWithBalanceAndExpensesByCategory() {
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Salário mensal", 500000L, Category.SALARY, TransactionType.INCOME, LocalDate.of(2026, 5, 1)));
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Supermercado", 32050L, Category.GROCERIES, TransactionType.EXPENSE, LocalDate.of(2026, 5, 5)));
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Padaria", 7950L, Category.GROCERIES, TransactionType.EXPENSE, LocalDate.of(2026, 5, 6)));
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Farmácia", 10000L, Category.PHARMA, TransactionType.EXPENSE, LocalDate.of(2026, 5, 7)));

        var summary = getFinancialSummaryUseCase.execute(null, null);

        assertThat(summary.transactionCount()).isEqualTo(4);
        assertThat(summary.totalIncome()).isEqualTo(5000.00);
        assertThat(summary.totalExpenses()).isEqualTo(500.00);
        assertThat(summary.balance()).isEqualTo(4500.00);
        assertThat(summary.expensesByCategory())
                .containsEntry("GROCERIES", 400.00)
                .containsEntry("PHARMA", 100.00)
                .doesNotContainKey("SALARY");
    }

    @Test
    void shouldFilterTransactionsByPeriodAndOptionalCategory() {
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Mercado abril", 20000L, Category.GROCERIES, TransactionType.EXPENSE, LocalDate.of(2026, 4, 20)));
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Mercado maio", 18000L, Category.GROCERIES, TransactionType.EXPENSE, LocalDate.of(2026, 5, 12)));
        persistTransactionUseCase.execute(new PersistTransactionInput(
                "Combustível maio", 25000L, Category.AUTO, TransactionType.EXPENSE, LocalDate.of(2026, 5, 15)));

        var mayAll = listTransactionsByPeriodUseCase.execute(
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31), null);
        assertThat(mayAll.count()).isEqualTo(2);
        assertThat(mayAll.totalExpenses()).isEqualTo(430.00);

        var mayGroceries = listTransactionsByPeriodUseCase.execute(
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31), Category.GROCERIES);
        assertThat(mayGroceries.count()).isEqualTo(1);
        assertThat(mayGroceries.transactions().getFirst().description()).isEqualTo("Mercado maio");
    }

    @Test
    void shouldUpdateExistingTransaction() {
        var created = persistTransactionUseCase.execute(new PersistTransactionInput(
                "Almoço", 3500L, Category.FOOD, TransactionType.EXPENSE, LocalDate.of(2026, 5, 10)));

        var updated = updateTransactionUseCase.execute(new UpdateTransactionInput(
                created.id(),
                "Almoço executivo",
                4500L,
                Category.FOOD,
                TransactionType.EXPENSE,
                LocalDate.of(2026, 5, 11)));

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated.description()).isEqualTo("Almoço executivo");
        assertThat(updated.value()).isEqualTo(45.00);
        assertThat(updated.occurredAt()).isEqualTo(LocalDate.of(2026, 5, 11));
    }

    @Test
    void shouldThrowWhenUpdatingNonExistentTransaction() {
        var randomId = UUID.randomUUID().toString();
        assertThatThrownBy(() -> updateTransactionUseCase.execute(
                new UpdateTransactionInput(randomId, "Teste", 1000L, Category.OTHER, TransactionType.EXPENSE, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(randomId);
    }

    @Test
    void shouldDeleteExistingAndHandleMissingTransaction() {
        var created = persistTransactionUseCase.execute(new PersistTransactionInput(
                "Cinema", 6000L, Category.LEISURE, TransactionType.EXPENSE, LocalDate.of(2026, 5, 12)));

        var deleted = deleteTransactionUseCase.execute(created.id());
        assertThat(deleted.deleted()).isTrue();
        assertThat(listTransactionsByCategoryUseCase.execute(Category.LEISURE)).isEmpty();

        var missing = deleteTransactionUseCase.execute(created.id());
        assertThat(missing.deleted()).isFalse();
    }
}

