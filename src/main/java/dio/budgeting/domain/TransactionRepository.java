package dio.budgeting.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    Optional<Transaction> findById(TransactionId id);

    List<Transaction> findAll();

    List<Transaction> findAllByCategory(Category category);

    List<Transaction> findAllByOccurredAtBetween(LocalDate startDate, LocalDate endDate);

    List<Transaction> findAllByCategoryAndOccurredAtBetween(Category category, LocalDate startDate, LocalDate endDate);

    void deleteById(TransactionId id);

    boolean existsById(TransactionId id);
}
