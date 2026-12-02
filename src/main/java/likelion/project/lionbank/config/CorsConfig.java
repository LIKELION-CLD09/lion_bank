package likelion.project.lionbank.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * React 프론트엔드에서 API를 호출할 수 있도록 허용하는 CORS 설정.
 *
 * <p>React 개발 서버(예: localhost:5173)와 Spring 서버(localhost:8080)는 포트가 달라 출처가 다르므로,
 * 허용하지 않으면 브라우저가 응답을 차단한다. 이 빈은 {@code SecurityConfig}의 {@code cors()}가 사용한다.
 */
@Configuration
public class CorsConfig {

    /**
     * @param allowedOrigins 허용할 프론트엔드 주소 목록. application.yml의 {@code app.cors.allowed-origins}에
     *                       쉼표로 구분해 적는다. 배포 시에는 환경 변수 APP_CORS_ALLOWED_ORIGINS로 덮어쓴다.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000}")
            List<String> allowedOrigins) {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        // 세션 쿠키(JSESSIONID)를 주고받으려면 필요하다. 이 옵션을 켜면 출처를 "*"로 열 수 없고 주소를 명시해야 한다.
        config.setAllowCredentials(true);
        // 브라우저가 사전 요청(OPTIONS) 결과를 1시간 동안 재사용해 요청 수를 줄인다.
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
