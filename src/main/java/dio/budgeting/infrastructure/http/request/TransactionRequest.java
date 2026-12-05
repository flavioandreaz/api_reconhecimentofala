package dio.budgeting.infrastructure.http.request;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.input.UpdateTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionType;

import java.time.LocalDate;

public record TransactionRequest(
        String description,
        Category category,
        long amount,
        TransactionType type,
        LocalDate occurredAt) {

    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, amount, category, type, occurredAt);
    }

    public UpdateTransactionInput toUpdateInput(String id) {
        return new UpdateTransactionInput(id, description, amount, category, type, occurredAt);
    }
}
