package likelion.project.lionbank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalRequest {

    @NotNull(message = "출금 금액을 입력해 주세요.")
    @Positive(message = "출금 금액은 0보다 커야 합니다.")
    private Long amount;

    @Size(max = 255, message = "메모는 255자 이하여야 합니다.")
    private String memo;
}
