package likelion.project.lionbank.dto;

import likelion.project.lionbank.common.TransactionType;
import likelion.project.lionbank.domain.AccountTransaction;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class TransactionItem {

    private final Long id;
    private final Long accountId;
    private final TransactionType transactionType;
    private final Long amount;
    private final Long balanceAfter;
    private final String memo;
    private final LocalDateTime createdAt;

    public TransactionItem(AccountTransaction at){
        this.id = at.getId();
        var account = switch (at.getTransactionType()) {
            case DEPOSIT, TRANSFER_IN -> at.getReceiverAccount();
            default -> at.getSenderAccount();
        };
        this.accountId = account != null ? account.getId() : null;
        this.transactionType = at.getTransactionType();
        this.amount = at.getAmount();
        this.balanceAfter = at.getBalanceAfter();
        this.memo = at.getMemo();
        this.createdAt = at.getCreatedAt();
    }

}
