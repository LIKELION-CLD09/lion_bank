package likelion.project.lionbank.config;

import likelion.project.lionbank.security.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.config.Customizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

/**
 * Spring Security 설정.
 *
 * <p>로그인 구현 전까지는 모든 요청을 허용하는 임시 설정이다.
 * 로그인 작업(feat/login)에서 접근 제한, 로그인·로그아웃 API, 401 응답 처리를 추가한다.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           SecurityContextRepository securityContextRepository,
                                           JsonAuthenticationEntryPoint authenticationEntryPoint) throws Exception {

        http
                // CorsConfig의 corsConfigurationSource 빈을 사용한다.
                .cors(Customizer.withDefaults())
                /*
                 * CSRF 토큰 검사는 끄고, 대신 세션 쿠키의 SameSite 속성(application.yaml)으로 완화한다.
                 * React가 같은 주소(개발: Vite 프록시, 배포: Spring 정적 파일)에서 호출하므로
                 * SameSite=Lax면 다른 사이트에서 시작된 POST 요청에는 세션 쿠키가 실리지 않는다.
                 * 더 엄격하게 하려면 csrf(csrf -> csrf.spa())로 토큰 검사를 켜고 React에서 토큰을 보내야 한다.
                 */
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                // 로그아웃도 AuthController에서 JSON으로 처리하므로 Security 기본 /logout 필터는 끈다.
                .logout(AbstractHttpConfigurer::disable)
                // 로그인 시 AuthController가 저장한 세션의 인증 정보를, 이후 요청마다 같은 저장소에서 읽는다.
                .securityContext(context -> context.securityContextRepository(securityContextRepository))
                .authorizeHttpRequests(auth -> auth
                        // 로그인 전에 호출해야 하는 API
                        .requestMatchers(HttpMethod.POST, "/api/users", "/api/users/login", "/api/users/logout")
                        .permitAll()
                        .requestMatchers("/api/**").authenticated()
                        // React 정적 파일(/, /assets/**), Swagger, actuator 등
                        .anyRequest().permitAll())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint));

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

    /** 인증 정보(SecurityContext)를 HTTP 세션에 저장·조회하는 저장소. 로그인 API와 필터가 함께 사용한다. */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /**
     * 로그인 API에서 아이디·비밀번호를 검증할 때 사용한다.
     *
     * <p>CustomUserDetailsService로 회원을 찾고 PasswordEncoder로 비밀번호를 비교한다.
     * 탈퇴 회원(isEnabled=false)은 비밀번호가 맞아도 DisabledException으로 거부된다.
     */
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}