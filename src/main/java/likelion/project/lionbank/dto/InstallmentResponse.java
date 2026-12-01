package likelion.project.lionbank.dto;

import likelion.project.lionbank.domain.Installment;
import lombok.Getter;

@Getter
public class InstallmentResponse {

    private final Long id;
    private final Long accountId;
    private final String accountName;
    private final String productName;
    private final Long totalAmount;
    private final Integer installmentMonths;
    private final Integer paidInstallments;
    private final Integer billingAnchorDate;

    public InstallmentResponse(Installment i) {
        this.id = i.getId();
        this.accountId = i.getAccount().getId();
        this.accountName = i.getAccount().getAccountName();
        this.productName = i.getProductName();
        this.totalAmount = i.getTotalAmount();
        this.installmentMonths = i.getInstallmentMonths();
        this.paidInstallments = i.getPaidInstallments();
        this.billingAnchorDate = i.getBillingAnchorDate();
    }
}
