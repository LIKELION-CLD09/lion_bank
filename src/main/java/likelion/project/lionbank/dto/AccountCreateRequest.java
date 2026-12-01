package likelion.project.lionbank.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountCreateRequest {

    @NotBlank
    private String accountNumber;

    @NotBlank @Size(max = 100)
    private String accountName;

    private Long balance;

    @NotBlank @Size(max = 100)
    private String bankName;

}
