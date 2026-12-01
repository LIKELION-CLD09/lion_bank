package likelion.project.lionbank.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.security.CustomUserDetails;
import likelion.project.lionbank.user.dto.LoginRequest;
import likelion.project.lionbank.user.dto.UserResponse;
import likelion.project.lionbank.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 로그인·로그아웃 API. 인증 결과를 HTTP 세션에 저장하고, 브라우저는 세션 쿠키(JSESSIONID)로 로그인 상태를 유지한다.
 *
 * <p>로그인 실패(아이디 없음, 비밀번호 틀림, 탈퇴 회원)는 AuthenticationManager가 AuthenticationException을 던지고,
 * 팀 공통 GlobalExceptionHandler가 401 UNAUTHORIZED로 응답한다. 실패 사유는 구분하지 않는다.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UserService userService;

    // 초기값이 있는 final 필드는 @RequiredArgsConstructor 생성자 주입 대상에서 빠진다.
    private final SecurityContextHolderStrategy securityContextHolderStrategy =
            SecurityContextHolder.getContextHolderStrategy();
    /** 세션 무효화 + 현재 요청의 인증 정보 제거 */
    private final SecurityContextLogoutHandler securityContextLogoutHandler = new SecurityContextLogoutHandler();
    /** 브라우저에 남은 세션 쿠키 삭제 */
    private final CookieClearingLogoutHandler cookieClearingLogoutHandler =
            new CookieClearingLogoutHandler("JSESSIONID");

    /**
     * 로그인. 성공하면 세션에 인증 정보를 저장하고 회원 정보를 반환한다.
     *
     * @return 200 + { success: true, data: 회원 정보 }. 실패 시 401 UNAUTHORIZED
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest loginRequest,
                                                           HttpServletRequest request,
                                                           HttpServletResponse response) {
        // 1. 아이디·비밀번호 검증. 실패하면 여기서 AuthenticationException이 던져진다.
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(loginRequest.loginId(), loginRequest.password()));

        // 2. 세션 고정 공격 방지: 로그인 전에 쓰던 세션이 있으면 ID를 새로 발급한다.
        //    (공격자가 미리 심어 둔 세션 ID로 로그인 상태를 가로채는 것을 막는다)
        //    formLogin을 쓰면 Security가 해 주지만, 직접 로그인 처리를 하므로 여기서 해야 한다.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        // 3. 인증 정보를 현재 요청과 세션에 저장한다.
        //    Spring Security 6부터는 세션 저장이 자동이 아니라서 saveContext를 직접 호출해야 다음 요청에서도 로그인이 유지된다.
        SecurityContext context = securityContextHolderStrategy.createEmptyContext();
        context.setAuthentication(authentication);
        securityContextHolderStrategy.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        CustomUserDetails loginUser = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(ApiResponse.ok(userService.getMyInfo(loginUser.getUserId())));
    }

    /**
     * 로그아웃. 세션을 무효화하고 세션 쿠키를 지운다.
     *
     * <p>이미 세션이 만료된 상태에서 호출해도 오류 없이 200을 반환해, React는 결과와 관계없이 로그인 화면으로 보내면 된다.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = securityContextHolderStrategy.getContext().getAuthentication();
        securityContextLogoutHandler.logout(request, response, authentication);
        cookieClearingLogoutHandler.logout(request, response, authentication);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
