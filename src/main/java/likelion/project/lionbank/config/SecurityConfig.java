package likelion.project.lionbank.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.config.Customizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Spring Security 설정.
 *
 * <p>로그인 구현 전까지는 모든 요청을 허용하는 임시 설정이다.
 * 로그인 작업(feat/login)에서 접근 제한, 로그인·로그아웃 API, 401 응답 처리를 추가한다.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // CorsConfig의 corsConfigurationSource 빈을 사용한다.
                // Security 필터보다 먼저 CORS를 처리해야 브라우저의 사전 요청(OPTIONS)이 막히지 않는다.
                .cors(Customizer.withDefaults())
                // TODO(담당자): 로그인 구현 시 CSRF 활성화 검토 (feat/login)
                //  세션 쿠키로 인증하므로, 끈 채로 두면 송금 같은 요청을 외부 사이트에서 위조할 수 있다.
                .csrf(AbstractHttpConfigurer::disable)
                // React가 화면을 담당하므로 Security 기본 로그인 폼과 Basic 인증은 쓰지 않는다.
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();
    }

    /**
    * 비밀번호 단방향 해시에 사용할 인코더. 회원가입 시 UserService에서 사용한다.
    *
    * <p>BCrypt는 해시마다 솔트를 자동으로 넣고 연산 비용을 조절할 수 있어 비밀번호 저장에 적합하다.
    */
    @Bean
    public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
}