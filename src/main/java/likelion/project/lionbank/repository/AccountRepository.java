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
    @Query( "FROM Account a " +
            "WHERE a.status = 'ACTIVE' " +
            "AND a.userId = :userId " +
            "ORDER BY a.createdAt DESC")
    List<Account> findByUserId(@Param("userId") Long userId);

    List<Account> findByUserIdAndStatusNot(Long userId, AccountStatus status);

}
