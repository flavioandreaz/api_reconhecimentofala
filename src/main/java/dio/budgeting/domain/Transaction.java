package dio.budgeting.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class Transaction {
    private TransactionId id;
    private String description;
    private long amount;
    private Category category;
    private TransactionType type;
    private LocalDate occurredAt;

    public Transaction(String description, long amount, Category category) {
        this(description, amount, category, TransactionType.EXPENSE, LocalDate.now());
    }

    public Transaction(String description, long amount, Category category, TransactionType type, LocalDate occurredAt) {
        this.id = new TransactionId();
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.type = type != null ? type : TransactionType.EXPENSE;
        this.occurredAt = occurredAt != null ? occurredAt : LocalDate.now();
    }

    public void update(String description, long amount, Category category, TransactionType type, LocalDate occurredAt) {
        if (description != null && !description.isBlank()) {
            this.description = description;
        }
        if (amount > 0) {
            this.amount = amount;
        }
        if (category != null) {
            this.category = category;
        }
        if (type != null) {
            this.type = type;
        }
        if (occurredAt != null) {
            this.occurredAt = occurredAt;
        }
    }
}
