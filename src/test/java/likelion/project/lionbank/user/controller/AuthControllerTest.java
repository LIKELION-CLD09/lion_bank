package likelion.project.lionbank.user.controller;

import likelion.project.lionbank.user.domain.User;
import likelion.project.lionbank.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 로그인·로그아웃·내 정보 조회 통합 테스트.
 *
 * <p>브라우저가 세션 쿠키로 로그인 상태를 유지하는 것처럼, 로그인 응답의 세션(MockHttpSession)을
 * 다음 요청에 그대로 실어 보내서 세션 기반 인증이 실제로 동작하는지 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")  // application-test.yaml(H2)을 사용
@Transactional           // 테스트마다 DB를 롤백해 서로 영향을 주지 않게 한다.
class AuthControllerTest {

    private static final String LOGIN_URL = "/api/users/login";
    private static final String LOGOUT_URL = "/api/users/logout";
    private static final String INFO_URL = "/api/users/info";

    private static final String LOGIN_ID = "lion01";
    private static final String PASSWORD = "password123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Nested
    @DisplayName("POST /api/users/login 로그인")
    class Login {

        @Test
        @DisplayName("성공하면 200과 회원 정보를 반환하고, 그 세션으로 내 정보 API를 호출할 수 있다")
        void success() throws Exception {
            saveUser();

            MvcResult result = mockMvc.perform(loginRequest(LOGIN_ID, PASSWORD))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.loginId").value(LOGIN_ID))
                    .andExpect(jsonPath("$.data.password").doesNotExist())
                    .andReturn();

            // 브라우저가 세션 쿠키를 다음 요청에 보내는 것과 같은 효과
            MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
            assertThat(session).isNotNull();

            mockMvc.perform(get(INFO_URL).session(session))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.loginId").value(LOGIN_ID));
        }

        @Test
        @DisplayName("로그인 전에 쓰던 세션이 있으면 로그인 후 세션 ID가 바뀐다 (세션 고정 공격 방지)")
        void changesSessionId() throws Exception {
            saveUser();
            MockHttpSession session = new MockHttpSession();
            String beforeId = session.getId();

            mockMvc.perform(loginRequest(LOGIN_ID, PASSWORD).session(session))
                    .andExpect(status().isOk());

            assertThat(session.getId()).isNotEqualTo(beforeId);
        }

        @Test
        @DisplayName("비밀번호가 틀리면 401 UNAUTHORIZED를 반환한다")
        void wrongPassword() throws Exception {
            saveUser();

            mockMvc.perform(loginRequest(LOGIN_ID, "wrong-password1"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));
        }

        @Test
        @DisplayName("존재하지 않는 아이디도 비밀번호 오류와 같은 401을 반환한다")
        void unknownUser() throws Exception {
            mockMvc.perform(loginRequest("nobody", PASSWORD))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));
        }

        @Test
        @DisplayName("탈퇴한 회원은 비밀번호가 맞아도 401을 반환한다")
        void withdrawnUser() throws Exception {
            User user = saveUser();
            user.withdraw();
            userRepository.flush();

            mockMvc.perform(loginRequest(LOGIN_ID, PASSWORD))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));
        }

        @Test
        @DisplayName("아이디나 비밀번호를 비우면 400 VALIDATION_ERROR를 반환한다")
        void blankInput() throws Exception {
            mockMvc.perform(loginRequest("", ""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
        }
    }

    @Nested
    @DisplayName("로그인 상태 확인과 로그아웃")
    class InfoAndLogout {

        @Test
        @DisplayName("로그인하지 않고 내 정보를 조회하면 401 JSON을 반환한다")
        void info_withoutLogin() throws Exception {
            mockMvc.perform(get(INFO_URL))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"))
                    .andExpect(jsonPath("$.message").value("로그인이 필요합니다."));
        }

        @Test
        @DisplayName("로그아웃하면 200을 반환하고, 같은 세션으로는 더 이상 내 정보를 조회할 수 없다")
        void logout() throws Exception {
            saveUser();
            MockHttpSession session = login();

            mockMvc.perform(post(LOGOUT_URL).session(session))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            mockMvc.perform(get(INFO_URL).session(session))
                    .andExpect(status().isUnauthorized());
        }
    }

    private User saveUser() {
        return userRepository.saveAndFlush(
                User.create(LOGIN_ID, "lion@example.com", passwordEncoder.encode(PASSWORD), "라이언"));
    }

    /** 로그인하고 그 세션을 돌려준다. 로그인 이후 동작을 검사하는 테스트의 준비 단계로 쓴다. */
    private MockHttpSession login() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(LOGIN_ID, PASSWORD))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    /**
     * React가 보내는 것과 같은 JSON 본문으로 로그인 요청을 만든다.
     * (Spring Boot 4의 Jackson 3 패키지 변경과 엮이지 않도록 JSON 문자열을 직접 만든다)
     */
    private MockHttpServletRequestBuilder loginRequest(String loginId, String password) {
        String body = """
                {
                  "loginId": "%s",
                  "password": "%s"
                }
                """.formatted(loginId, password);

        return post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }
}
