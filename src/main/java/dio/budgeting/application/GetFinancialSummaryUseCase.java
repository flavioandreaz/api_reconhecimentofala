package dio.budgeting.application;

import dio.budgeting.application.output.FinancialSummaryOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GetFinancialSummaryUseCase {
    private final TransactionRepository transactionRepository;

    public GetFinancialSummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "get-financial-summary", description = "Retorna o resumo financeiro com total de receitas, total de despesas, saldo atual e gastos agrupados por categoria. Pode filtrar opcionalmente por período (startDate e endDate).")
    public FinancialSummaryOutput execute(
            @ToolParam(description = "Data inicial do período no formato YYYY-MM-DD (opcional)", required = false) LocalDate startDate,
            @ToolParam(description = "Data final do período no formato YYYY-MM-DD (opcional)", required = false) LocalDate endDate) {

        List<Transaction> transactions = (startDate != null && endDate != null)
                ? transactionRepository.findAllByOccurredAtBetween(startDate, endDate)
                : transactionRepository.findAll();

        long totalIncomeCents = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount)
                .sum();

        long totalExpensesCents = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToLong(Transaction::getAmount)
                .sum();

        Map<String, Double> expensesByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().name(),
                        LinkedHashMap::new,
                        Collectors.summingLong(Transaction::getAmount)))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> toReais(entry.getValue()),
                        (a, b) -> a,
                        LinkedHashMap::new));

        return new FinancialSummaryOutput(
                toReais(totalIncomeCents),
                toReais(totalExpensesCents),
                toReais(totalIncomeCents - totalExpensesCents),
                transactions.size(),
                expensesByCategory,
                startDate,
                endDate);
    }

    private double toReais(long cents) {
        return BigDecimal.valueOf(cents, 2).doubleValue();
    }
}

