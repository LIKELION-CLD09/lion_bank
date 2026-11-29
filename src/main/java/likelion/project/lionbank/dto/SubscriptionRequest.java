package likelion.project.lionbank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;

@Schema(description = "정기 구독 생성 요청")
@Getter
public class SubscriptionRequest {

    @Schema(description = "정기 구독 결제 계좌 ID", example = "1")
    @NotNull
    private Long accountId;

    @Schema(description = "구독 상품명", example = "Netflix")
    @NotBlank
    @Size(max=100)
    private String productName;

    @Schema(description = "매월 결제 금액 (원)", example = "17000")
    @NotNull @Positive
    private Long amount;

    @Schema(description = "매월 결제일", example = "15")
    @NotNull @Min(1) @Max(31)
    private Integer billingAnchorDate;
}
