package dio.budgeting.application;

import dio.budgeting.application.input.UpdateTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateTransactionUseCase {
    private final TransactionRepository transactionRepository;

    public UpdateTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "update-transaction", description = "Atualiza uma transação financeira existente pelo seu ID (UUID). Permite alterar descrição, valor em centavos, categoria, tipo ou data.")
    public TransactionOutput execute(UpdateTransactionInput input) {
        var transactionId = new TransactionId(UUID.fromString(input.id()));
        var transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada para o ID: " + input.id()));

        transaction.update(
                input.description(),
                input.amount(),
                input.category(),
                input.type(),
                input.occurredAt());

        var updated = transactionRepository.save(transaction);
        return TransactionOutput.from(updated);
    }
}

