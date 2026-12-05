package dio.budgeting.application;

import dio.budgeting.application.output.DeleteTransactionOutput;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteTransactionUseCase {
    private final TransactionRepository transactionRepository;

    public DeleteTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "delete-transaction", description = "Exclui uma transação financeira existente pelo seu ID (UUID)")
    public DeleteTransactionOutput execute(
            @ToolParam(description = "ID (UUID) da transação a ser excluída") String id) {
        var transactionId = new TransactionId(UUID.fromString(id));
        if (!transactionRepository.existsById(transactionId)) {
            return new DeleteTransactionOutput(id, false, "Transação não encontrada para o ID informado.");
        }

        transactionRepository.deleteById(transactionId);
        return new DeleteTransactionOutput(id, true, "Transação excluída com sucesso.");
    }
}

