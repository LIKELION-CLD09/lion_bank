package likelion.project.lionbank.transaction.service;

import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.transaction.entity.AccountTransaction;
import likelion.project.lionbank.transaction.repository.AccountTransactionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountTransactionService {

    private final AccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;

    // 입금 처리
    @Transactional
    public void deposit(Long accountId, Long amount, String memo) {

        // 1. 계좌 조회
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));

        // 2. 금액 검증
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("입금 금액은 0보다 커야 합니다.");
        }

        // 3. 계좌 잔액 증가
        account.deposit(amount);

        // 4. 거래내역 생성
        AccountTransaction transaction = new AccountTransaction(
                null,
                account.getId(),
                null,
                "DEPOSIT",
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(account.getBalance()),
                memo
        );

        // 5. 거래내역 저장
        transactionRepository.save(transaction);
    }

    // 출금 처리
    @Transactional
    public void withdraw(Long accountId, Long amount, String memo) {

        // 1. 계좌 조회
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));

        // 2. 금액 검증
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("출금 금액은 0보다 커야 합니다.");
        }

        // 3. 계좌 잔액 감소
        account.withdraw(amount);

        // 4. 거래내역 생성
        AccountTransaction transaction = new AccountTransaction(
                account.getId(),
                null,
                null,
                "WITHDRAWAL",
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(account.getBalance()),
                memo
        );

        // 5. 거래내역 저장
        transactionRepository.save(transaction);
    }
}