package likelion.project.lionbank.service;

import likelion.project.lionbank.common.*;
import likelion.project.lionbank.common.exception.ForbiddenException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.dto.*;
import likelion.project.lionbank.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InstallmentRepository installmentRepository;
    private final UserRepository userRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final AccountTransactionRepository accountTransactionRepository;

    /* ----------------------- 계좌 method ----------------------- */

    // 계좌 생성
    @Transactional
    public Long createAccount(String loginId, AccountCreateRequest req){


        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));

        Account account = Account.builder()
                .user(user)
                .accountNumber(generateUniqueAccountNumber())
                .accountName(req.getAccountName())
                .status(AccountStatus.ACTIVE)
                .balance(req.getBalance())
                .bankName(req.getBankName())
                .build();

        return accountRepository.save(account).getId();
    }

    // 계좌 목록 조회
    @Transactional(readOnly = true)
    public List<AccountListResponse> getAccountList(String loginId){


        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));


        return accountRepository
                .findByUserId(user.getId())
                .stream()
                .map(AccountListResponse::new)
                .toList();

    }

    // 계좌 상세 조회
    @Transactional(readOnly = true)
    public AccountDetailResponse getAccountInfo(Long id, String loginId){

        Account account = checkAccount(id);
        authAccount(account, loginId);

        return new AccountDetailResponse(account);

    }

    // 계좌 삭제
    @Transactional
    public void deleteAccount(Long id, String loginId) {

        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if(account.getStatus().equals(AccountStatus.DELETED))
            throw new NotFoundException("해지된 계좌입니다.");

        authAccount(account, loginId);

        if(account.getBalance() != 0)
            throw new IllegalArgumentException("계좌에 잔액이 남아있습니다.");

        if (subscriptionRepository.existsByAccountIdAndStatus(account.getId(), SubscriptionStatus.ACTIVE))
            throw new IllegalArgumentException("구독을 해지해야 합니다.");
        if (installmentRepository.existsByAccountIdAndStatus(account.getId(), InstallmentStatus.ACTIVE))
            throw new IllegalArgumentException("할부를 납부해야 합니다.");

        account.setStatus(AccountStatus.DELETED);

    }

    // 계좌 정보 수정
    @Transactional
    public void updateAccount(Long id, String loginId, AccountUpdateRequest req){

        Account account = checkAccount(id);
        authAccount(account, loginId);

        account.update(req);

    }

    // 송금
    @Transactional
    public String transfer(Long id, String loginId, TransferRequest req){

        // 검증
        if(req.getAmount() == null || req.getAmount() <= 0)
            throw new IllegalArgumentException("송금 금액은 0보다 커야 합니다.");

        Account senderAccount = checkAccount(id);
        authAccount(senderAccount, loginId);

        Account receiverAccount = checkAccount(req.getReceiverAccountNumber());

        if(senderAccount.getId().equals(receiverAccount.getId()))
            throw new IllegalArgumentException("송금 계좌와 받을 계좌가 동일합니다.");

        if(!receiverAccount.getBankName().equals(req.getReceiverBankName()))
            throw new NotFoundException("은행에 해당 계좌를 찾을 수 없습니다.");

        // 입출금 반영
        senderAccount.withdraw(req.getAmount());
        receiverAccount.deposit(req.getAmount());

        // UUID 생성
        String transferId = UUID.randomUUID().toString();

        // 송금 거래내역 생성
        AccountTransaction senderTransaction = AccountTransaction.builder()
                .senderAccount(senderAccount)
                .receiverAccount(receiverAccount)
                .transferId(transferId)
                .amount(req.getAmount())
                .balanceAfter(senderAccount.getBalance())
                .memo(req.getMemo() + "에게 송금")
                .transactionType(TransactionType.TRANSFER_OUT)
                .build();

        // 수취 거래내역 생성
        AccountTransaction receiverTransaction = AccountTransaction.builder()
                .senderAccount(senderAccount)
                .receiverAccount(receiverAccount)
                .transferId(transferId)
                .amount(req.getAmount())
                .balanceAfter(receiverAccount.getBalance())
                .memo(senderAccount.getUser().getName() + "이(가) 송금")
                .transactionType(TransactionType.TRANSFER_IN)
                .build();

        accountTransactionRepository.save(senderTransaction);
        accountTransactionRepository.save(receiverTransaction);

        return transferId;

    }

    private String generateUniqueAccountNumber() {

        for (int i = 0; i < 10; i++) {

            String number = accountNumberGenerator.generate();
            if (!accountRepository.existsByAccountNumber(number)) return number;

        }

        throw new IllegalStateException("계좌번호 생성에 실패했습니다. 잠시 후 다시 시도해주세요.");

    }

    /* ----------------------- 검증 ----------------------- */

    // 계좌 존재여부 확인
    public Account checkAccount(Long id){

        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        validateStatus(account);

        return account;

    }

    public Account checkAccount(String accountNumber){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        validateStatus(account);

        return account;

    }

    public void validateStatus(Account account){

        if(account.getStatus().equals(AccountStatus.DELETED))
            throw new NotFoundException("해지된 계좌입니다.");
        if(account.getStatus().equals(AccountStatus.FREEZED))
            throw new NotFoundException("동결된 계좌입니다.");

    }

    // 사용자 권한 확인
    public void authAccount(Account account, String loginId){

        if(!account.getUser().getLoginId().equals(loginId))
            throw new ForbiddenException("계좌 권한이 없습니다.");

    }

}
