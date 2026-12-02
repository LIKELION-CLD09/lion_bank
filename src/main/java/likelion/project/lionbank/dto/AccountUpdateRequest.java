package likelion.project.lionbank.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountUpdateRequest {

    @NotBlank @Size(max = 100)
    private String accountName;

}
