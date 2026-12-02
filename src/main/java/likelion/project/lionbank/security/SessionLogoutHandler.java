package likelion.project.lionbank.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

/**
 * 현재 요청의 로그인 세션을 끝낸다. 로그아웃과 회원 탈퇴에서 함께 사용한다.
 *
 * <p>세션 무효화, 현재 요청의 인증 정보 제거, 브라우저의 세션 쿠키 삭제를 한 번에 처리한다.
 * 이미 세션이 없거나 만료된 상태에서 호출해도 오류 없이 지나간다.
 */
@Component
public class SessionLogoutHandler {

    private final SecurityContextHolderStrategy securityContextHolderStrategy =
            SecurityContextHolder.getContextHolderStrategy();
    /** 세션 무효화 + 현재 요청의 인증 정보 제거 */
    private final SecurityContextLogoutHandler securityContextLogoutHandler = new SecurityContextLogoutHandler();
    /** 브라우저에 남은 세션 쿠키 삭제 */
    private final CookieClearingLogoutHandler cookieClearingLogoutHandler =
            new CookieClearingLogoutHandler("JSESSIONID");

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = securityContextHolderStrategy.getContext().getAuthentication();
        securityContextLogoutHandler.logout(request, response, authentication);
        cookieClearingLogoutHandler.logout(request, response, authentication);
    }
}
