package likelion.project.lionbank.dto;

import likelion.project.lionbank.domain.AccountTransaction;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class TransactionItem {

    private final String transactionType;
    private final Long amount;
    private final Long balanceAfter;
    private final String memo;
    private final LocalDateTime createdAt;

    public TransactionItem(AccountTransaction at){
        this.transactionType = at.getTransactionType();
        this.amount = at.getAmount();
        this.balanceAfter = at.getBalanceAfter();
        this.memo = at.getMemo();
        this.createdAt = at.getCreatedAt();
    }

}
