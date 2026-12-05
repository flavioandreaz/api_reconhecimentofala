package dio.budgeting.application.output;

import java.time.LocalDate;
import java.util.Map;

public record FinancialSummaryOutput(
        double totalIncome,
        double totalExpenses,
        double balance,
        int transactionCount,
        Map<String, Double> expensesByCategory,
        LocalDate startDate,
        LocalDate endDate) {
}

