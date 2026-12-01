package likelion.project.lionbank.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class InstallmentUpdateRequest {

    private Long accountId;

    @Size(max = 100)
    private String productName;

    @Positive
    private Long totalAmount;

    @Min(2)
    private Integer installmentMonths;

    @Min(1)
    @Max(31)
    private Integer billingAnchorDate;

    @PositiveOrZero
    private Integer paidInstallments;
}
