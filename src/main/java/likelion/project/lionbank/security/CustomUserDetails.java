package likelion.project.lionbank.security;

import likelion.project.lionbank.user.domain.User;
import lombok.Getter;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 로그인한 회원 정보. 로그인에 성공하면 세션에 저장되고,
 * 컨트롤러에서는 {@code @AuthenticationPrincipal CustomUserDetails}로 꺼내 쓴다.
 *
 * <p>User 엔티티를 그대로 담지 않고 필요한 값만 복사한다. 엔티티를 세션에 넣으면
 * 직렬화 문제가 생기고, 세션에 남은 오래된 값이 DB와 달라질 수 있기 때문이다.
 * 계좌 등 본인 소유 데이터를 검사할 때는 {@link #getUserId()}를 사용한다.
 */
@Getter
public class CustomUserDetails implements UserDetails, CredentialsContainer {

    private static final List<GrantedAuthority> DEFAULT_AUTHORITIES =
            List.of(new SimpleGrantedAuthority("ROLE_USER"));

    private final Long userId;
    private final String loginId;
    private final String name;
    private final boolean active;

    /** 비밀번호 해시. 인증이 끝나면 {@link #eraseCredentials()}로 지워져 세션에는 남지 않는다. */
    private String password;

    public CustomUserDetails(User user) {
        this.userId = user.getId();
        this.loginId = user.getLoginId();
        this.password = user.getPassword();
        this.name = user.getName();
        this.active = user.isActive();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 현재는 일반 회원 권한만 있다. 관리자 기능이 생기면 User에 역할 컬럼을 추가한다.
        return DEFAULT_AUTHORITIES;
    }

    /** Spring Security의 username으로 로그인 아이디를 사용한다. */
    @Override
    public String getUsername() {
        return loginId;
    }

    /** 탈퇴(DELETED) 회원은 false를 반환해 로그인을 막는다. */
    @Override
    public boolean isEnabled() {
        return active;
    }

    /**
     * 비밀번호 비교가 끝난 뒤 Spring Security가 호출한다.
     * 세션에 비밀번호 해시가 남지 않도록 지운다.
     */
    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}
