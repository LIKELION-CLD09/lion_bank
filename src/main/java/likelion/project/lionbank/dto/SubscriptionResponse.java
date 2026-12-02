package likelion.project.lionbank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import likelion.project.lionbank.domain.Subscription;
import lombok.Getter;

@Schema(description = "정기 구독 목록 조회 응답")
@Getter
public class SubscriptionResponse {

    @Schema(description = "정기 구독 ID", example = "1")
    private final Long id;
    @Schema(description = "정기 구독 결제 계좌 ID", example = "1")
    private final Long accountId;
    @Schema(description = "정기 구독 결제 계좌명", example = "생활비 통장")
    private final String accountName;
    @Schema(description = "구독 상품명", example = "Netflix")
    private final String productName;
    @Schema(description = "매월 결제 금액 (원)", example = "17000")
    private final Long amount;
    @Schema(description = "매월 결제일", example = "15")
    private final Integer billingAnchorDate;

    public SubscriptionResponse(Subscription s) {
        this.id = s.getId();
        this.accountId = s.getAccount().getId();
        this.accountName = s.getAccount().getAccountName();
        this.productName = s.getProductName();
        this.amount = s.getAmount();
        this.billingAnchorDate = s.getBillingAnchorDate();
    }
}
