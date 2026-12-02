package likelion.project.lionbank.repository;

import likelion.project.lionbank.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    // accountNumber 중복 확인
    boolean existsByAccountNumber(String accountNumber);

    // 상태와 관계없이 해당 사용자의 모든 계좌를 최신순으로 조회
    @Query("""
    SELECT a
    FROM Account a
    WHERE a.user.id = :userId
    ORDER BY a.createdAt DESC
    """)
    List<Account> findByUserId(@Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findByAccountNumber(String receiverAccountNumber);

}
