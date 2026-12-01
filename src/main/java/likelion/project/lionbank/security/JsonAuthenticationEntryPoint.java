package likelion.project.lionbank.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 로그인하지 않은 상태로 인증이 필요한 API를 호출하면 401과 ApiResponse 형식의 JSON을 응답한다.
 *
 * <p>Spring Security의 기본 동작은 로그인 페이지로 리다이렉트하거나 빈 401을 보내는 것인데,
 * React는 JSON으로 받아야 로그인 화면으로 보내는 처리를 할 수 있다.
 *
 * <p>이 검사는 Spring MVC보다 앞단인 Security 필터에서 일어나서 {@code GlobalExceptionHandler}가
 * 잡을 수 없다. 그래서 여기서 직접 응답을 쓴다. 내용이 고정된 문장이라 JSON 라이브러리 없이 문자열로 만든다.
 */
@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    /** 팀 공통 ApiResponse.fail(...)과 같은 형식 */
    private static final String BODY =
            "{\"success\":false,\"data\":null,\"message\":\"로그인이 필요합니다.\",\"errorCode\":\"UNAUTHORIZED\"}";

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // 지정하지 않으면 한글 메시지가 깨질 수 있다.
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(BODY);
    }
}
