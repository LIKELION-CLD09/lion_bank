package likelion.project.lionbank.service;

import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.common.TransactionType;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.AccountTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountTransactionService {

    private final AccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;

    @Transactional
    public void deposit(Long userId, Long accountId, Long amount, String memo) {
        validateRequest(userId, accountId, amount, memo);
        Account account = findActiveOwnedAccount(userId, accountId);
        account.deposit(amount);
        saveTransaction(account, TransactionType.DEPOSIT, amount, memo);
    }

    @Transactional
    public void withdraw(Long userId, Long accountId, Long amount, String memo) {
        validateRequest(userId, accountId, amount, memo);
        Account account = findActiveOwnedAccount(userId, accountId);
        account.withdraw(amount);
        saveTransaction(account, TransactionType.WITHDRAWAL, amount, memo);
    }

    private void validateRequest(Long userId, Long accountId, Long amount, String memo) {
        if (userId == null) {
            throw new AccessDeniedException("로그인이 필요합니다.");
        }
        if (accountId == null || accountId <= 0) {
            throw new IllegalArgumentException("올바른 계좌 ID를 입력해 주세요.");
        }
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("거래 금액은 0보다 커야 합니다.");
        }
        if (memo != null && memo.length() > 255) {
            throw new IllegalArgumentException("메모는 255자 이하여야 합니다.");
        }
    }

    private Account findActiveOwnedAccount(Long userId, Long accountId) {
        // 잔액 조회부터 거래내역 저장까지 같은 계좌의 입출금을 직렬화한다.
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if (!userId.equals(account.getUser().getId())) {
            throw new AccessDeniedException("본인 소유의 계좌만 이용할 수 있습니다.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("해지되거나 동결된 계좌는 거래할 수 없습니다.");
        }
        return account;
    }

    private void saveTransaction(Account account, TransactionType type, Long amount, String memo) {
        // 계좌 변경과 거래내역 저장은 호출한 메서드의 트랜잭션에서 함께 커밋/롤백된다.
        transactionRepository.save(AccountTransaction.builder()
                .senderAccount(type == TransactionType.WITHDRAWAL ? account : null)
                .receiverAccount(type == TransactionType.DEPOSIT ? account : null)
                .transactionType(type)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .memo(memo)
                .build());
    }
}
