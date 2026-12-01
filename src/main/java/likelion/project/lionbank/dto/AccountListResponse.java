package likelion.project.lionbank.dto;

import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.domain.Account;
import lombok.Getter;

@Getter
public class AccountListResponse {

    private final Long id;
    private final String accountNumber;
    private final String accountName;
    private final Long balance;
    private final String bankName;
    private final AccountStatus status;

    public AccountListResponse(Account a){
        this.id = a.getId();
        this.accountNumber = a.getAccountNumber();
        this.accountName = a.getAccountName();
        this.balance = a.getBalance();
        this.bankName = a.getBankName();
        this.status = a.getStatus();
    }

}
