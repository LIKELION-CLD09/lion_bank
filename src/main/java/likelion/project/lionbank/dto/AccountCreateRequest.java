package likelion.project.lionbank.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Builder
public class AccountCreateRequest {

    @NotBlank
    private String accountNumber;

    @NotBlank @Size(max = 100)
    private String accountName;

    @NotBlank
    private Long balance;

    @NotBlank @Size(max = 100)
    private String bankName;

}
