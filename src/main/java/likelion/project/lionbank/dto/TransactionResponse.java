package likelion.project.lionbank.dto;

import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import lombok.*;

import java.time.LocalDateTime;

@Getter
public class TransactionResponse {

    private final Long id;
    private final Account receiverAccountId;
    private final Account senderAccountId;
    private final String transferId;
    private final String transactionType;
    private final Long amount;
    private final Long balanceAfter;
    private final String memo;
    private final LocalDateTime createdAt;

    public TransactionResponse(AccountTransaction at){
        this.id = at.getId();
        this.receiverAccountId = at.getReceiverAccount();
        this.senderAccountId = at.getSenderAccount();
        this.transferId = at.getTransferId();
        this.transactionType = at.getTransactionType();
        this.amount = at.getAmount();
        this.balanceAfter = at.getBalanceAfter();
        this.memo = at.getMemo();
        this.createdAt = at.getCreatedAt();
    }

}
