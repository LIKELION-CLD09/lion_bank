package likelion.project.lionbank.service;

import jakarta.transaction.Transactional;
import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.dto.*;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    @Transactional
    public PageResponse<TransactionItem> getTransactionList(
            String userName, String keyword, Long accountId, Pageable pageable){

        /*
        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
         */

        if(accountId != null){
            Account account = accountService.checkAccount(accountId);
            accountService.authAccount(account, userName);
        }

        Page<AccountTransaction> page = (keyword == null || keyword.isBlank())
                ? ((accountId == null)
                    ? transactionRepository.findByUserId(1L, pageable) // user.getId()로 변경
                    : transactionRepository.findByAccountId(accountId, pageable))
                : ((accountId == null)
                    ? transactionRepository.findByKeywordAndUserId(keyword, 1L, pageable) // user.getId()로 변경
                    : transactionRepository.findByKeywordAndAccountId(keyword, accountId, pageable));

        return new PageResponse<>(page.map(TransactionItem::new));

    }

    @Transactional
    public TransactionResponse getTransactionInfo(String userName, Long transactionId){

        AccountTransaction accountTransaction = checkTransaction(transactionId);

        authTransaction(accountTransaction, userName);

        return new TransactionResponse(accountTransaction);

    }

    @Transactional
    public AccountTransaction checkTransaction(Long transactionId){

        AccountTransaction accountTransaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new NotFoundException("거래 내역을 찾을 수 없습니다."));

        return accountTransaction;

    }

    public void authTransaction(AccountTransaction transaction, String userName){

        /*
        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));

        if(!isOwner(transaction.getReceiverAccount(), user.getId())
            && !isOwner(transaction.getSenderAccount(), user.getId()))
            throw new DuplicateException("계좌 권한이 없습니다.");

         */

    }

    private boolean isOwner(Account account, Long userId){
        // return account != null && account.getUser().getId().equals(userId);
        return false;
    }

}
