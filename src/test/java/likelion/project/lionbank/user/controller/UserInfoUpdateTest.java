package likelion.project.lionbank.user.controller;

import likelion.project.lionbank.user.domain.User;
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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * PATCH /api/users/info 회원 정보 수정 통합 테스트.
 *
 * <p>실제로 로그인해서 받은 세션으로 수정 요청을 보내, 로그인 확인부터 DB 반영까지 함께 검증한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")  // application-test.yaml(H2)을 사용
@Transactional           // 테스트마다 DB를 롤백해 서로 영향을 주지 않게 한다.
class UserInfoUpdateTest {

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
    @DisplayName("로그인하지 않고 수정하면 401을 반환한다")
    void withoutLogin() throws Exception {
        mockMvc.perform(patch(INFO_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("currentPassword", PASSWORD, "name", "새이름"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("이름만 보내면 이름만 바뀌고, 내 정보 조회에도 반영된다")
    void changeNameOnly() throws Exception {
        saveUser(LOGIN_ID, "lion@example.com");
        MockHttpSession session = login(LOGIN_ID, PASSWORD);

        mockMvc.perform(patch(INFO_URL).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("currentPassword", PASSWORD, "name", "새이름"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("새이름"))
                .andExpect(jsonPath("$.data.email").value("lion@example.com"));

        mockMvc.perform(get(INFO_URL).session(session))
                .andExpect(jsonPath("$.data.name").value("새이름"));
    }

    @Test
    @DisplayName("비밀번호를 바꾸면 새 비밀번호로만 로그인할 수 있다")
    void changePassword() throws Exception {
        saveUser(LOGIN_ID, "lion@example.com");
        MockHttpSession session = login(LOGIN_ID, PASSWORD);

        Map<String, String> body = new LinkedHashMap<>();
        body.put("currentPassword", PASSWORD);
        body.put("newPassword", "newpass456");
        body.put("newPasswordConfirm", "newpass456");

        mockMvc.perform(patch(INFO_URL).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(body)))
                .andExpect(status().isOk());

        mockMvc.perform(loginRequest(LOGIN_ID, PASSWORD))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest(LOGIN_ID, "newpass456"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("현재 비밀번호가 틀리면 400 BAD_REQUEST를 반환한다")
    void wrongCurrentPassword() throws Exception {
        saveUser(LOGIN_ID, "lion@example.com");
        MockHttpSession session = login(LOGIN_ID, PASSWORD);

        mockMvc.perform(patch(INFO_URL).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("currentPassword", "wrong-password1", "name", "새이름"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("현재 비밀번호가 일치하지 않습니다."));
    }

    @Test
    @DisplayName("다른 회원이 쓰는 이메일로 바꾸려 하면 409 DUPLICATE를 반환한다")
    void duplicateEmail() throws Exception {
        saveUser(LOGIN_ID, "lion@example.com");
        saveUser("other01", "other@example.com");
        MockHttpSession session = login(LOGIN_ID, PASSWORD);

        mockMvc.perform(patch(INFO_URL).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("currentPassword", PASSWORD, "email", "other@example.com"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE"));
    }

    @Test
    @DisplayName("현재 비밀번호만 보내고 바꿀 항목이 없으면 400을 반환한다")
    void noChanges() throws Exception {
        saveUser(LOGIN_ID, "lion@example.com");
        MockHttpSession session = login(LOGIN_ID, PASSWORD);

        mockMvc.perform(patch(INFO_URL).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("currentPassword", PASSWORD))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("수정할 항목을 입력해 주세요."));
    }

    @Test
    @DisplayName("이름을 공백으로 보내면 빈 값으로 바꾸지 않고 400 VALIDATION_ERROR를 반환한다")
    void blankName() throws Exception {
        saveUser(LOGIN_ID, "lion@example.com");
        MockHttpSession session = login(LOGIN_ID, PASSWORD);

        mockMvc.perform(patch(INFO_URL).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("currentPassword", PASSWORD, "name", "   "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    private void saveUser(String loginId, String email) {
        userRepository.saveAndFlush(User.create(loginId, email, passwordEncoder.encode(PASSWORD), "라이언"));
    }

    /** 로그인하고 그 세션을 돌려준다. 브라우저가 세션 쿠키를 다음 요청에 보내는 것과 같은 효과를 낸다. */
    private MockHttpSession login(String loginId, String password) throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(loginId, password))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private MockHttpServletRequestBuilder loginRequest(String loginId, String password) {
        return post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("loginId", loginId, "password", password)));
    }

    /**
     * 보낸 항목만 들어간 JSON 본문을 만든다. (PATCH는 바꿀 항목만 보내므로 필드 구성이 매번 다르다)
     * Spring Boot 4의 Jackson 3 패키지 변경과 엮이지 않도록 문자열로 직접 만든다. 테스트 값에는 따옴표가 없다.
     */
    private String json(Map<String, String> fields) {
        return fields.entrySet().stream()
                .map(entry -> "\"" + entry.getKey() + "\":\"" + entry.getValue() + "\"")
                .collect(Collectors.joining(",", "{", "}"));
    }
}
