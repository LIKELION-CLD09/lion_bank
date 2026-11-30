package likelion.project.lionbank.service;

import jakarta.transaction.Transactional;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.dto.*;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    /*
    @Transactional
    public PageResponse<TransactionItem> getTransactionList(
            String userName, String keyword, Long accountId, Pageable pageable){

        if(accountId != null){
            Account account = accountService.checkAccount(accountId);
            accountService.authAccount(account, userName);
        }

        Page<AccountTransaction> page = (keyword == null || keyword.isBlank())
                ? ((accountId == null)
                    ? transactionRepository.findByAll(pageable)
                    : transactionRepository.findByDeletedFalse(accountId, pageable))
                : ((accountId == null)
                    ? transactionRepository.findByAllKeyword(keyword, pageable)
                    : transactionRepository.findByKeyword(keyword, accountId, pageable));

        return new PageResponse<>(page.map(TransactionItem::new));

    }
    */

}
