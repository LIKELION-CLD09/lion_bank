package likelion.project.lionbank.service;

import jakarta.transaction.Transactional;
import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.dto.AccountListResponse;
import likelion.project.lionbank.dto.AccountRequest;
import likelion.project.lionbank.dto.AccountDetailResponse;
import likelion.project.lionbank.dto.DepositWithdrawRequest;
import likelion.project.lionbank.repository.AccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    /* ----------------------- 계좌 method ----------------------- */

    // 계좌 생성
    @Transactional
    public Long createAccount(String userName, AccountRequest req){

        /*
        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
         */

        if(accountRepository.existsByAccountNumber(req.getAccountNumber())){
            throw new DuplicateException("이미 사용중인 accountNumber입니다.");
        }

        Account account = Account.builder()
                .accountNumber(req.getAccountNumber())
                .accountName(req.getAccountName())
                .balance(req.getBalance())
                .bankName(req.getBankName())
                .build();

        return accountRepository.save(account).getId();
    }

    // 계좌 목록 조회
    @Transactional
    public List<AccountListResponse> getAccountList(String userName){

        /*
        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
         */

        return accountRepository
                .findByUserId(1L) /* user.getId()으로 수정 */
                .stream()
                .map(AccountListResponse::new)
                .toList();

    }

    // 계좌 상세 조회
    @Transactional
    public AccountDetailResponse getAccountInfo(Long id){

        Account account = checkAccount(id);

        return new AccountDetailResponse(account);

    }

    // 계좌 삭제
    @Transactional
    public void deleteAccount(Long id, String userName){

        Account account = checkAccount(id);
        authAccount(account, userName);

        account.setStatus("DELETED");

    }

    // 계좌 정보 수정
    @Transactional
    public void updateAccount(Long id, String userName, AccountRequest req){

        Account account = checkAccount(id);
        authAccount(account, userName);

        account.update(req);

    }

    /* ----------------------- 거래 method ----------------------- */

    public void deposit(Long id, String userName, DepositWithdrawRequest req){

        Account account = checkAccount(id);
        authAccount(account, userName);

        account.deposit(req.getAmount());

    }

    public void withdraw(Long id, String userName, DepositWithdrawRequest req){

        Account account = checkAccount(id);
        authAccount(account, userName);

        account.withdraw(req.getAmount());

    }

    /* ----------------------- 검증 ----------------------- */

    // 계좌 존재여부 확인
    public Account checkAccount(Long id){

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if(account.getStatus().equals("DELETED")) throw new NotFoundException("해지된 계좌입니다.");
        if(account.getStatus().equals("FREEZED")) throw new NotFoundException("동결된 계좌입니다.");

        return account;

    }

    // 사용자 권한 확인
    public void authAccount(Account account, String userName){

         /*
        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));

        if(account.getUser().getId().equals(user.getId()))
            throw new DuplicateException("계좌 권한이 없습니다.");
        */

    }

}
