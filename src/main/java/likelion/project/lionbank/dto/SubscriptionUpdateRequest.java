package likelion.project.lionbank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Schema(description = "정기 구독 수정 요청(보낸 필드만 수정)")
@Getter
public class SubscriptionUpdateRequest {

    @Schema(description = "정기 구독 결제 계좌 ID", example = "1")
    private Long accountId;

    @Schema(description = "구독 상품명", example = "Netflix")
    @Size(max = 100)
    private String productName;

    @Schema(description = "매월 결제 금액 (원)", example = "17000")
    @Positive
    private Long amount;

    @Schema(description = "매월 결제일", example = "15")
    @Min(1) @Max(31)
    private Integer billingAnchorDate;
}
