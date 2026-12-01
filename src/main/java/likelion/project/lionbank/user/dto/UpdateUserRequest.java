package likelion.project.lionbank.user.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 회원 정보 수정 요청 본문 (PATCH /api/users/info).
 *
 * <p>바꿀 항목만 보내고, 보내지 않은(null) 항목은 그대로 둔다.
 * 검증 애너테이션은 null이면 통과하므로 "보낸 경우에만" 형식을 검사하게 된다.
 * 단, 빈 문자열("")이나 공백만 보내면 빈 값으로 바꾸려는 것으로 보고 거부한다.
 *
 * @param currentPassword    본인 확인용 현재 비밀번호. 어떤 항목을 바꾸든 항상 필요하다.
 * @param newPassword        회원가입과 같은 비밀번호 규칙. newPasswordConfirm과 같이 보내야 한다.
 * @param newPasswordConfirm 새 비밀번호 확인. 일치 여부는 서비스에서 검사한다.
 */
public record UpdateUserRequest(

        @NotBlank(message = "현재 비밀번호를 입력해 주세요.")
        String currentPassword,

        // ".*\\S.*": 공백이 아닌 글자가 하나 이상 있어야 한다. (null은 검사하지 않음)
        @Pattern(regexp = ".*\\S.*", message = "이름을 입력해 주세요.")
        @Size(max = 50, message = "이름은 50자 이하로 입력해 주세요.")
        String name,

        // @Email은 빈 문자열을 통과시키므로 빈 값 거부용 @Pattern을 함께 둔다.
        @Pattern(regexp = ".*\\S.*", message = "이메일을 입력해 주세요.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 255, message = "이메일은 255자 이하로 입력해 주세요.")
        String email,

        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[\\x21-\\x7E]{8,64}$",
                message = "새 비밀번호는 영문과 숫자를 포함해 8~64자로 입력해 주세요. (공백·한글 불가)"
        )
        String newPassword,

        String newPasswordConfirm
) {

    /** 바꿀 항목이 하나도 없는지. JSON 필드가 아니라 서버 판단용이라 문서와 변환에서 제외한다. */
    @JsonIgnore
    public boolean hasNoChanges() {
        return name == null && email == null && !isPasswordChangeRequested();
    }

    /** 새 비밀번호나 새 비밀번호 확인 중 하나라도 보냈다면 비밀번호 변경 요청으로 본다. */
    @JsonIgnore
    public boolean isPasswordChangeRequested() {
        return newPassword != null || newPasswordConfirm != null;
    }

    /** record의 기본 toString은 모든 값을 출력하므로, 로그에 비밀번호가 남지 않도록 가린다. */
    @Override
    public String toString() {
        return "UpdateUserRequest[name=" + name + ", email=" + email
                + ", currentPassword=****, newPassword=" + (newPassword == null ? "null" : "****") + "]";
    }
}
