package dio.budgeting.infrastructure.http.response;

import dio.budgeting.application.output.TransactionOutput;

import java.time.LocalDate;

public record TransactionResponse(
        String id,
        String category,
        String description,
        String type,
        LocalDate occurredAt,
        double amount) {

    public static TransactionResponse from(TransactionOutput output) {
        return new TransactionResponse(
                output.id(),
                output.category(),
                output.description(),
                output.type(),
                output.occurredAt(),
                output.value());
    }
}
