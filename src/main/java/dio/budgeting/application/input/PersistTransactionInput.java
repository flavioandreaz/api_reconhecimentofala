package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDate;

public record PersistTransactionInput(
        @ToolParam(description = "Descrição da transação financeira") String description,
        @ToolParam(description = "Valor da transação em centavos (ex: R$ 50,00 = 5000)") long amount,
        @ToolParam(description = "Categoria da transação") Category category,
        @ToolParam(description = "Tipo da transação: EXPENSE para despesa/gasto ou INCOME para receita/ganho. Padrão: EXPENSE", required = false) TransactionType type,
        @ToolParam(description = "Data da transação no formato YYYY-MM-DD. Padrão: data atual", required = false) LocalDate occurredAt) {

    public PersistTransactionInput(String description, long amount, Category category) {
        this(description, amount, category, TransactionType.EXPENSE, LocalDate.now());
    }
}
