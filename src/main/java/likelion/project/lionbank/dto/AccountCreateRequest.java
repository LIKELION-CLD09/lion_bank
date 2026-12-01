package likelion.project.lionbank.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountCreateRequest {

    @NotBlank @Size(max = 100)
    private String accountName;

    @NotNull @PositiveOrZero
    private Long balance;

    @NotBlank @Size(max = 100)
    private String bankName;

}
