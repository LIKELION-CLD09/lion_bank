package likelion.project.lionbank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;

@Schema(description = "할부 부분 수정 요청")
@Getter
public class InstallmentUpdateRequest {

    @Schema(description = "할부 결제 계좌 ID", example = "1")
    private Long accountId;

    @Schema(description = "할부 상품명", example = "노트북")
    @Size(max = 100)
    private String productName;

    @Schema(description = "할부 총액 (원)", example = "72000")
    @Positive
    private Long totalAmount;

    @Schema(description = "전체 할부 개월 수", example = "12")
    @Min(2)
    private Integer installmentMonths;

    @Schema(description = "매월 결제일", example = "15")
    @Min(1)
    @Max(31)
    private Integer billingAnchorDate;

    @Schema(description = "납부 완료 회차", example = "4")
    @PositiveOrZero
    private Integer paidInstallments;
}
