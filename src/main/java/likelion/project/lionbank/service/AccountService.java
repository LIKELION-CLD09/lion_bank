package likelion.project.lionbank.service;

import likelion.project.lionbank.common.AccountNumberGenerator;
import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.common.InstallmentStatus;
import likelion.project.lionbank.common.SubscriptionStatus;
import likelion.project.lionbank.common.exception.ForbiddenException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.dto.AccountListResponse;
import likelion.project.lionbank.dto.AccountCreateRequest;
import likelion.project.lionbank.dto.AccountDetailResponse;
import likelion.project.lionbank.dto.AccountUpdateRequest;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.SubscriptionRepository;
import likelion.project.lionbank.repository.InstallmentRepository;
import likelion.project.lionbank.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InstallmentRepository installmentRepository;
    private final UserRepository userRepository;
    private final AccountNumberGenerator accountNumberGenerator;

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
    public AccountDetailResponse getAccountInfo(Long id, String userName){

        Account account = checkAccount(id);
        authAccount(account, userName);

        return new AccountDetailResponse(account);

    }

    // 계좌 삭제
    @Transactional
    public void deleteAccount(Long id, String userName) {

        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if(account.getStatus().equals(AccountStatus.DELETED))
            throw new NotFoundException("해지된 계좌입니다.");

        authAccount(account, userName);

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
    public void updateAccount(Long id, String userName, AccountUpdateRequest req){

        Account account = checkAccount(id);
        authAccount(account, userName);

        account.update(req);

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

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if(account.getStatus().equals(AccountStatus.DELETED))
            throw new NotFoundException("해지된 계좌입니다.");
        if(account.getStatus().equals(AccountStatus.FREEZED))
            throw new NotFoundException("동결된 계좌입니다.");

        return account;

    }

    // 사용자 권한 확인
    public void authAccount(Account account, String loginId){

        if(!account.getUser().getLoginId().equals(loginId))
            throw new ForbiddenException("계좌 권한이 없습니다.");

    }

}
