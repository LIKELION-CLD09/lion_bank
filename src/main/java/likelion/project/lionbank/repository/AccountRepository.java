package likelion.project.lionbank.repository;

import jakarta.persistence.LockModeType;
import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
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

    /**
     * 회원의 계좌 중 상태가 statuses에 속하는 계좌를 쓰기 락을 걸고 조회한다. (회원 탈퇴용)
     *
     * <p>PESSIMISTIC_WRITE는 MySQL에서 {@code SELECT ... FOR UPDATE}로 실행된다.
     * 이 트랜잭션이 끝날 때까지 다른 트랜잭션이 같은 계좌 행을 수정하지 못하고 기다리므로,
     * "잔액 0원 확인 → 해지" 사이에 입금이 끼어드는 것을 막는다.
     * 락은 트랜잭션 안에서만 의미가 있으므로 반드시 @Transactional 메서드에서 호출해야 한다.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT a
    FROM Account a
    WHERE a.user.id = :userId
      AND a.status IN :statuses
    """)
    List<Account> findAllForUpdateByUserIdAndStatusIn(
            @Param("userId") Long userId,
            @Param("statuses") Collection<AccountStatus> statuses
    );
}