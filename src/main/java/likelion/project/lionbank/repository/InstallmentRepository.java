package likelion.project.lionbank.repository;

import likelion.project.lionbank.domain.Installment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {
}
