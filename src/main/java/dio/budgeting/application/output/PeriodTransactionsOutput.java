package dio.budgeting.application.output;

import java.time.LocalDate;
import java.util.List;

public record PeriodTransactionsOutput(
        LocalDate startDate,
        LocalDate endDate,
        int count,
        double totalIncome,
        double totalExpenses,
        double balance,
        List<TransactionOutput> transactions) {
}

