package likelion.project.lionbank.repository;

import likelion.project.lionbank.domain.AccountTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<AccountTransaction, Long> {

    @Query("SELECT at FROM AccountTransaction at " +
            "LEFT JOIN at.receiverAccount ra " +
            "LEFT JOIN at.senderAccount sa " +
            "WHERE (at.transactionType != 'TRANSFER_OUT' AND ra.user.id = :userId) " +
            "OR (at.transactionType != 'TRANSFER_IN' AND sa.user.id = :userId) ")
    Page<AccountTransaction> findByUserId(@Param("userId") Long userId,
                                          Pageable pageable);

    @Query("FROM AccountTransaction at " +
            "WHERE (at.transactionType <> 'TRANSFER_OUT' AND at.receiverAccount.id = :accountId) " +
            "OR (at.transactionType <> 'TRANSFER_IN' AND at.senderAccount.id = :accountId) ")
    Page<AccountTransaction> findByAccountId(@Param("accountId") Long accountId,
                                             Pageable pageable);

    @Query("SELECT at FROM AccountTransaction at " +
            "LEFT JOIN at.receiverAccount ra " +
            "LEFT JOIN at.senderAccount sa " +
            "WHERE ((at.transactionType <> 'TRANSFER_OUT' AND ra.user.id = :userId) " +
            "OR (at.transactionType <> 'TRANSFER_IN' AND sa.user.id = :userId)) " +
            "AND at.memo LIKE %:keyword% ")
    Page<AccountTransaction> findByKeywordAndUserId(@Param("keyword") String keyword,
                                                    @Param("userId") Long userId,
                                                    Pageable pageable);

    @Query("FROM AccountTransaction at " +
            "WHERE ((at.transactionType <> 'TRANSFER_OUT' AND at.receiverAccount.id = :accountId) " +
            "OR (at.transactionType <> 'TRANSFER_IN' AND at.senderAccount.id = :accountId)) " +
            "AND at.memo LIKE %:keyword% ")
    Page<AccountTransaction> findByKeywordAndAccountId(@Param("keyword") String keyword,
                                                       @Param("accountId") Long accountId,
                                                       Pageable pageable);

}