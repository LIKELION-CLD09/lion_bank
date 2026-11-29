package likelion.project.lionbank.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import likelion.project.lionbank.user.domain.User;
import likelion.project.lionbank.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원가입 API 통합 테스트. 컨트롤러부터 DB(H2)까지 실제로 거쳐 응답 형식과 CORS 설정을 검증한다.
 *
 * <p>Spring Boot 4 기준. {@code @AutoConfigureMockMvc}는 spring-boot-starter-webmvc-test 모듈에 있다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")  // application-test.yaml(H2)을 사용
@Transactional           // 테스트마다 DB를 롤백해 서로 영향을 주지 않게 한다.
class UserControllerTest {

    private static final String SIGNUP_URL = "/api/users";
    private static final String PASSWORD = "password123";
    /** vite.config.js의 server.port와 같은 React 개발 서버 주소 */
    private static final String FRONTEND_ORIGIN = "http://localhost:3000";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Nested
    @DisplayName("POST /api/users 회원가입")
    class Signup {

        @Test
        @DisplayName("성공하면 201과 ApiResponse로 감싼 회원 정보를 반환하고, 비밀번호는 포함하지 않는다")
        void success() throws Exception {
            mockMvc.perform(signupRequest("lion01", "Lion@Example.com", PASSWORD, PASSWORD, "라이언"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").isNumber())
                    .andExpect(jsonPath("$.data.loginId").value("lion01"))
                    .andExpect(jsonPath("$.data.email").value("lion@example.com"))
                    .andExpect(jsonPath("$.data.password").doesNotExist());

            // 응답뿐 아니라 DB에도 평문이 아닌 해시로 저장됐는지 확인한다.
            User saved = userRepository.findAll().get(0);
            assertThat(saved.getPassword()).isNotEqualTo(PASSWORD);
            assertThat(passwordEncoder.matches(PASSWORD, saved.getPassword())).isTrue();
        }

        @Test
        @DisplayName("입력 형식이 틀리면 400 VALIDATION_ERROR를 반환한다")
        void invalidInput() throws Exception {
            mockMvc.perform(signupRequest("AB!", "lion@example.com", PASSWORD, PASSWORD, "라이언"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));

            assertThat(userRepository.count()).isZero();
        }

        @Test
        @DisplayName("비밀번호 확인이 다르면 400 BAD_REQUEST를 반환한다")
        void passwordMismatch() throws Exception {
            mockMvc.perform(signupRequest("lion01", "lion@example.com", PASSWORD, "different123", "라이언"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("비밀번호가 일치하지 않습니다."));
        }

        @Test
        @DisplayName("이미 사용 중인 아이디면 409 DUPLICATE를 반환한다")
        void duplicateLoginId() throws Exception {
            userRepository.saveAndFlush(
                    User.create("lion01", "first@example.com", passwordEncoder.encode(PASSWORD), "라이언"));

            mockMvc.perform(signupRequest("lion01", "second@example.com", PASSWORD, PASSWORD, "라이언"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.errorCode").value("DUPLICATE"))
                    .andExpect(jsonPath("$.message").value("이미 사용 중인 아이디입니다."));
        }
    }

    @Nested
    @DisplayName("CORS")
    class Cors {

        @Test
        @DisplayName("React 개발 서버 주소의 사전 요청(OPTIONS)은 쿠키 전송과 함께 허용한다")
        void allowedOrigin() throws Exception {
            // 브라우저가 실제 요청 전에 보내는 사전 요청을 흉내 낸다.
            mockMvc.perform(options(SIGNUP_URL)
                            .header("Origin", FRONTEND_ORIGIN)
                            .header("Access-Control-Request-Method", "POST"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND_ORIGIN))
                    .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        }

        @Test
        @DisplayName("허용하지 않은 주소의 요청은 거부한다")
        void disallowedOrigin() throws Exception {
            mockMvc.perform(options(SIGNUP_URL)
                            .header("Origin", "http://evil.example.com")
                            .header("Access-Control-Request-Method", "POST"))
                    .andExpect(status().isForbidden());
        }
    }

    /**
     * React가 보내는 것과 같은 JSON 본문으로 회원가입 요청을 만든다.
     *
     * <p>Spring Boot 4는 JSON 라이브러리가 Jackson 3으로 바뀌어 ObjectMapper 패키지가 달라졌다.
     * 버전에 따라 깨지지 않도록 JSON 문자열을 직접 만든다. (테스트 값에 따옴표가 없어 안전하다)
     */
    private MockHttpServletRequestBuilder signupRequest(String loginId, String email, String password,
                                                        String passwordConfirm, String name) {
        String body = """
                {
                  "loginId": "%s",
                  "email": "%s",
                  "password": "%s",
                  "passwordConfirm": "%s",
                  "name": "%s"
                }
                """.formatted(loginId, email, password, passwordConfirm, name);

        return post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }
}
