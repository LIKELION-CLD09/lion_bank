package likelion.project.lionbank.repository;

import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    // accountNumber 중복 확인
    public boolean existsByAccountNumber(String accountNumber);

    // userId의 계좌 목록 찾기
    @Query("""
    SELECT a
    FROM Account a
    WHERE a.status = :status
      AND a.user.id = :userId
    ORDER BY a.createdAt DESC
    """)
    List<Account> findByUserIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") AccountStatus status
    );
}
