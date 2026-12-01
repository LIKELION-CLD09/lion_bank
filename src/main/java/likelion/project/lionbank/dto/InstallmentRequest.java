package likelion.project.lionbank.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class InstallmentRequest {

    @NotNull
    private Long accountId;

    @NotBlank
    @Size(max=100)
    private String productName;

    @NotNull
    @Positive
    private Long totalAmount;

    @NotNull
    @Min(2)
    private Integer installmentMonths;

    @NotNull
    @Min(1)
    @Max(31)
    private Integer billingAnchorDate;

    @NotNull
    @PositiveOrZero
    private Integer paidInstallments;
}
