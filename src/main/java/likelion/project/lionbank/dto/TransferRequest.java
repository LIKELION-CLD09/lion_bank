package likelion.project.lionbank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferRequest {

    @NotBlank
    private String receiverBankName;

    @NotBlank
    private String receiverAccountNumber;

    @NotNull
    private Long amount;

    @NotBlank @Size(max = 255)
    private String memo;

}
