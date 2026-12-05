package dio.budgeting.application.output;

public record DeleteTransactionOutput(
        String id,
        boolean deleted,
        String message) {
}

