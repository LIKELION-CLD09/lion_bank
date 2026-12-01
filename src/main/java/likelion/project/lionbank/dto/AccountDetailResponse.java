package likelion.project.lionbank.dto;


import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.domain.Account;
import lombok.*;

import java.time.LocalDateTime;

@Getter
public class AccountDetailResponse {

    private final Long id;
    // private final String userName;
    private final String accountNumber;
    private final String accountName;
    private final Long balance;
    private final String bankName;
    private final AccountStatus status;
    private final LocalDateTime createAt;
    private final LocalDateTime updateAt;


    public AccountDetailResponse(Account a){
        this.id = a.getId();
        // this.userName = a.getUser().getNickname();
        this.accountNumber = a.getAccountNumber();
        this.accountName = a.getAccountName();
        this.balance = a.getBalance();
        this.bankName = a.getBankName();
        this.status = a.getStatus();
        this.createAt = a.getCreatedAt();
        this.updateAt = a.getUpdatedAt();
    }

}
