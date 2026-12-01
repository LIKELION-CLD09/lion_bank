package likelion.project.lionbank.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 로그인 요청 본문 (POST /api/users/login).
 *
 * <p>형식 검사(아이디 패턴 등)는 하지 않는다. 틀린 형식이면 어차피 회원을 찾지 못해 로그인에 실패하고,
 * 형식 오류를 따로 알려 주면 가입 규칙이 노출되기 때문이다.
 */
public record LoginRequest(

        @NotBlank(message = "아이디를 입력해 주세요.")
        String loginId,

        @NotBlank(message = "비밀번호를 입력해 주세요.")
        String password
) {

    /** record의 기본 toString은 모든 값을 출력하므로, 로그에 비밀번호가 남지 않도록 가린다. */
    @Override
    public String toString() {
        return "LoginRequest[loginId=" + loginId + ", password=****]";
    }
}
