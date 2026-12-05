package dio.budgeting.application;

import dio.budgeting.application.output.PeriodTransactionsOutput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ListTransactionsByPeriodUseCase {
    private final TransactionRepository transactionRepository;

    public ListTransactionsByPeriodUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "list-transactions-by-period", description = "Lista transações financeiras em um intervalo de datas (startDate até endDate), com filtro opcional por categoria, incluindo totais do período")
    public PeriodTransactionsOutput execute(
            @ToolParam(description = "Data inicial no formato YYYY-MM-DD") LocalDate startDate,
            @ToolParam(description = "Data final no formato YYYY-MM-DD") LocalDate endDate,
            @ToolParam(description = "Categoria opcional para filtrar as transações do período", required = false) Category category) {

        LocalDate effectiveStart = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();

        List<Transaction> transactions = category != null
                ? transactionRepository.findAllByCategoryAndOccurredAtBetween(category, effectiveStart, effectiveEnd)
                : transactionRepository.findAllByOccurredAtBetween(effectiveStart, effectiveEnd);

        long totalIncomeCents = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount)
                .sum();

        long totalExpensesCents = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToLong(Transaction::getAmount)
                .sum();

        List<TransactionOutput> outputs = transactions.stream()
                .map(TransactionOutput::from)
                .toList();

        return new PeriodTransactionsOutput(
                effectiveStart,
                effectiveEnd,
                outputs.size(),
                toReais(totalIncomeCents),
                toReais(totalExpensesCents),
                toReais(totalIncomeCents - totalExpensesCents),
                outputs);
    }

    private double toReais(long cents) {
        return BigDecimal.valueOf(cents, 2).doubleValue();
    }
}

