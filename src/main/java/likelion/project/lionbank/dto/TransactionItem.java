package likelion.project.lionbank.dto;

import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class TransactionItem {

    private final Long id;
    private final Account receiverAccountId;
    private final Account senderAccountId;
    private final String transferId;
    private final String transactionType;
    private final Long amount;
    private final Long balanceAfter;
    private final String memo;
    private final LocalDateTime createdAt;

    public TransactionItem(AccountTransaction a){
        this.id = a.getId();
        this.receiverAccountId = a.getReceiverAccount();
        this.senderAccountId = a.getSenderAccount();
        this.transferId = a.getTransferId();
        this.transactionType = a.getTransactionType();
        this.amount = a.getAmount();
        this.balanceAfter = a.getBalanceAfter();
        this.memo = a.getMemo();
        this.createdAt = a.getCreatedAt();
    }

}
