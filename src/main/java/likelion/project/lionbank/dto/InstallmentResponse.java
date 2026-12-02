package likelion.project.lionbank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import likelion.project.lionbank.common.InstallmentStatus;
import likelion.project.lionbank.domain.Installment;
import lombok.Getter;

@Schema(description = "할부 목록 조회 응답")
@Getter
public class InstallmentResponse {

    @Schema(description = "할부 ID", example = "1")
    private final Long id;
    @Schema(description = "할부 결제 계좌 ID", example = "1")
    private final Long accountId;
    @Schema(description = "할부 결제 계좌명", example = "생활비 통장")
    private final String accountName;
    @Schema(description = "할부 상품명", example = "노트북")
    private final String productName;
    @Schema(description = "매월 결제 금액 (원)", example = "6000")
    private final Long monthlyAmount;
    @Schema(description = "전체 할부 개월 수", example = "12")
    private final Integer installmentMonths;
    @Schema(description = "납부 완료 회차", example = "4")
    private final Integer paidInstallments;
    @Schema(description = "매월 결제일", example = "15")
    private final Integer billingAnchorDate;
    @Schema(description = "할부 상태 (ACTIVE: 납부 중, COMPLETED: 납부 완료)", example = "ACTIVE")
    private final InstallmentStatus status;

    public InstallmentResponse(Installment i) {
        this.id = i.getId();
        this.accountId = i.getAccount().getId();
        this.accountName = i.getAccount().getAccountName();
        this.productName = i.getProductName();
        this.monthlyAmount = i.getTotalAmount() / i.getInstallmentMonths();
        this.installmentMonths = i.getInstallmentMonths();
        this.paidInstallments = i.getPaidInstallments();
        this.billingAnchorDate = i.getBillingAnchorDate();
        this.status = i.getStatus();
    }
}
