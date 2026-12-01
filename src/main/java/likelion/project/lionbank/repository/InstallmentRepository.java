package likelion.project.lionbank.repository;

import likelion.project.lionbank.common.InstallmentStatus;
import likelion.project.lionbank.domain.Installment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {
    @EntityGraph(attributePaths = "account")
    List<Installment> findByAccountUserUsernameAndStatusIn(String username, List<InstallmentStatus> statuses);

    boolean existsByAccountIdAndStatus(Long accountId, InstallmentStatus status);
}
