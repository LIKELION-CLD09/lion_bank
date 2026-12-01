package likelion.project.lionbank.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 회원 탈퇴 요청 본문 (DELETE /api/users/info).
 *
 * <p>로그인된 PC를 다른 사람이 쓰거나 세션이 탈취된 경우에도 계정이 탈퇴되지 않도록 비밀번호를 한 번 더 받는다.
 */
public record WithdrawRequest(

        @NotBlank(message = "비밀번호를 입력해 주세요.")
        String password
) {

    /** record의 기본 toString은 모든 값을 출력하므로, 로그에 비밀번호가 남지 않도록 가린다. */
    @Override
    public String toString() {
        return "WithdrawRequest[password=****]";
    }
}
