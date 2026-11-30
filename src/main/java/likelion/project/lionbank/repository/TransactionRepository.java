package likelion.project.lionbank.repository;

import likelion.project.lionbank.domain.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<AccountTransaction, Long> {
}
