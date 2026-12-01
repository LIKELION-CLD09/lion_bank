package likelion.project.lionbank.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import likelion.project.lionbank.user.domain.User;
import likelion.project.lionbank.user.domain.UserStatus;
import likelion.project.lionbank.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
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

/**
 * DELETE /api/users/info 회원 탈퇴 통합 테스트.
 *
 * <p>탈퇴 후 세션이 바로 끊기는지, 다시 로그인할 수 없는지까지 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")  // application-test.yaml(H2)을 사용
@Transactional           // 테스트마다 DB를 롤백해 서로 영향을 주지 않게 한다.
class WithdrawTest {

    private static final String INFO_URL = "/api/users/info";
    private static final String LOGIN_ID = "lion01";
    private static final String PASSWORD = "password123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("로그인하지 않고 탈퇴하면 401을 반환한다")
    void withoutLogin() throws Exception {
        mockMvc.perform(withdrawRequest(PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("비밀번호가 틀리면 400을 반환하고, 탈퇴되지 않아 계속 이용할 수 있다")
    void wrongPassword() throws Exception {
        saveUser();
        MockHttpSession session = login(PASSWORD);

        mockMvc.perform(withdrawRequest("wrong-password1").session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"));

        mockMvc.perform(get(INFO_URL).session(session))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("탈퇴하면 상태가 DELETED로 바뀌고, 세션이 끊기며, 다시 로그인할 수 없다")
    void success() throws Exception {
        saveUser();
        MockHttpSession session = login(PASSWORD);

        mockMvc.perform(withdrawRequest(PASSWORD).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 1. DB: 행은 남아 있고 상태만 DELETED (소프트 삭제)
        User user = userRepository.findByLoginId(LOGIN_ID).orElseThrow();
        assertThat(user.getStatus()).isEqualTo(UserStatus.DELETED);

        // 2. 세션: 같은 세션으로는 더 이상 API를 호출할 수 없다
        mockMvc.perform(get(INFO_URL).session(session))
                .andExpect(status().isUnauthorized());

        // 3. 재로그인: 비밀번호가 맞아도 로그인할 수 없다
        mockMvc.perform(loginRequest(PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    private void saveUser() {
        userRepository.saveAndFlush(
                User.create(LOGIN_ID, "lion@example.com", passwordEncoder.encode(PASSWORD), "라이언"));
    }

    /** 로그인하고 그 세션을 돌려준다. 브라우저가 세션 쿠키를 다음 요청에 보내는 것과 같은 효과를 낸다. */
    private MockHttpSession login(String password) throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(password))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private MockHttpServletRequestBuilder loginRequest(String password) {
        return post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"loginId\":\"" + LOGIN_ID + "\",\"password\":\"" + password + "\"}");
    }

    /** React의 axios.delete(url, { data: { password } })와 같은 요청: DELETE + JSON 본문 */
    private MockHttpServletRequestBuilder withdrawRequest(String password) {
        return delete(INFO_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"" + password + "\"}");
    }
}
