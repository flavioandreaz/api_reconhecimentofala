package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDate;

public record UpdateTransactionInput(
        @ToolParam(description = "ID (UUID) da transação a ser atualizada") String id,
        @ToolParam(description = "Nova descrição da transação", required = false) String description,
        @ToolParam(description = "Novo valor da transação em centavos (ex: R$ 50,00 = 5000). Informe 0 ou omita para manter o valor atual", required = false) long amount,
        @ToolParam(description = "Nova categoria da transação", required = false) Category category,
        @ToolParam(description = "Novo tipo da transação (EXPENSE ou INCOME)", required = false) TransactionType type,
        @ToolParam(description = "Nova data da transação no formato YYYY-MM-DD", required = false) LocalDate occurredAt) {
}

