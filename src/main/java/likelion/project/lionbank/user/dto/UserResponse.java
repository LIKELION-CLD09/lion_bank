package likelion.project.lionbank.user.dto;

import likelion.project.lionbank.user.domain.User;

/**
 * 회원 정보 응답 본문.
 *
 * <p>엔티티를 그대로 반환하지 않고 필요한 값만 담는다. 엔티티를 직접 반환하면
 * 비밀번호 해시 같은 내부 값이 응답에 섞여 나갈 수 있다.
 */
public record UserResponse(Long id, String loginId, String email, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getLoginId(), user.getEmail(), user.getName());
    }
}
