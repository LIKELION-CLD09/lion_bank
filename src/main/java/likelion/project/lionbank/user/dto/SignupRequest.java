package likelion.project.lionbank.user.dto;

import jakarta.validation.constraints.*;

/**
 * 회원가입 요청 본문 (POST /api/users).
 *
 * <p>형식을 {@code @Pattern}으로 검사하는 필드는 {@code @NotBlank} 대신 {@code @NotNull}을 쓴다.
 * 빈 문자열은 {@code @Pattern}에서 걸리므로, 둘 다 붙이면 같은 필드의 오류가 두 개 내려간다.
 *
 * @param password 공백을 제외한 ASCII 문자(영문·숫자·특수문자)만 허용한다. BCrypt는 72바이트까지만
 *                 처리하므로 한글처럼 여러 바이트인 문자를 막고, 최대 64자로 제한해 72바이트를 넘지 않게 한다.
 */
public record SignupRequest(

        @NotNull(message = "아이디를 입력해 주세요.")
        @Pattern(regexp = "^[a-z0-9]{4,20}$", message = "아이디는 영문 소문자와 숫자 4~20자로 입력해 주세요.")
        String loginId,

        @NotBlank(message = "이메일을 입력해 주세요.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 255, message = "이메일은 255자 이하로 입력해 주세요.")
        String email,

        @NotNull(message = "비밀번호를 입력해 주세요.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[\\x21-\\x7E]{8,64}$",
                message = "비밀번호는 영문과 숫자를 포함해 8~64자로 입력해 주세요. (공백·한글 불가)"
        )
        String password,

        @NotBlank(message = "비밀번호 확인을 입력해 주세요.")
        String passwordConfirm,

        @NotBlank(message = "이름을 입력해 주세요.")
        @Size(max = 50, message = "이름은 50자 이하로 입력해 주세요.")
        String name
) {

    public boolean isPasswordMatched() {
        return password != null && password.equals(passwordConfirm);
    }
}
