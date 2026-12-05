package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionOutput(
        String id,
        String description,
        String category,
        String type,
        LocalDate occurredAt,
        double value) {

    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(
                transaction.getId().uuid().toString(),
                transaction.getDescription(),
                transaction.getCategory().name(),
                transaction.getType().name(),
                transaction.getOccurredAt(),
                BigDecimal.valueOf(transaction.getAmount(), 2).doubleValue());
    }
}
