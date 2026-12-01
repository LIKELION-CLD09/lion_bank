package likelion.project.lionbank.service;

import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.common.exception.ForbiddenException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.dto.*;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.TransactionRepository;
import likelion.project.lionbank.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountService accountService;

    @Transactional(readOnly = true)
    public PageResponse<TransactionItem> getTransactionList(
            String userName, String keyword, Long accountId, Pageable pageable){

        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));

        if(accountId != null){
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
            if(account.getStatus() == AccountStatus.DELETED)
                throw new NotFoundException("해지된 계좌입니다.");
            accountService.authAccount(account, userName);
        }

        boolean hasKeyword = keyword != null && !keyword.isBlank();
        Page<AccountTransaction> page;

        if (accountId != null) {
            page = hasKeyword
                    ? transactionRepository.findByKeywordAndAccountId(keyword, accountId, pageable)
                    : transactionRepository.findByAccountId(accountId, pageable);
        } else {
            page = hasKeyword
                    ? transactionRepository.findByKeywordAndUserId(keyword, user.getId(), pageable)
                    : transactionRepository.findByUserId(user.getId(), pageable);
        }

        return new PageResponse<>(page.map(TransactionItem::new));

    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionInfo(String userName, Long transactionId){

        AccountTransaction accountTransaction = checkTransaction(transactionId);
        authTransaction(accountTransaction, userName);

        return new TransactionResponse(accountTransaction);

    }

    /* ----------------------- 검증 ----------------------- */

    public AccountTransaction checkTransaction(Long transactionId){

        AccountTransaction accountTransaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new NotFoundException("거래 내역을 찾을 수 없습니다."));

        return accountTransaction;

    }

    private void authTransaction(AccountTransaction transaction, String userName) {

        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));

        if (!canView(transaction, user.getId())) {
            throw new ForbiddenException("거래 내역 조회 권한이 없습니다.");
        }

    }

    private boolean canView(AccountTransaction transaction, Long userId) {

        return switch (transaction.getTransactionType()) {
            case TRANSFER_OUT -> isOwner(transaction.getSenderAccount(), userId);
            case TRANSFER_IN -> isOwner(transaction.getReceiverAccount(), userId);
            default -> isOwner(transaction.getReceiverAccount(), userId)
                    || isOwner(transaction.getSenderAccount(), userId);
        };

    }

    private boolean isOwner(Account account, Long userId){

        return account != null && account.getUser().getId().equals(userId);

    }

}
