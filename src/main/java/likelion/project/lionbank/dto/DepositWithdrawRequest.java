package likelion.project.lionbank.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Builder
public class DepositWithdrawRequest {

    @NotBlank
    private Long amount;

}
