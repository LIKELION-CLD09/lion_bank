package likelion.project.lionbank.service;

import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.domain.UserStatus;
import likelion.project.lionbank.dto.SignupRequest;
import likelion.project.lionbank.dto.UpdateUserRequest;
import likelion.project.lionbank.dto.UserResponse;
import likelion.project.lionbank.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * UserService 단위 테스트.
 *
 * <p>Spring을 띄우지 않고 리포지토리와 인코더를 가짜(Mock)로 바꿔, 서비스의 판단 로직만 빠르게 검증한다.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("회원가입 시 비밀번호를 암호화하고 이메일을 소문자로 바꿔 ACTIVE 상태로 저장한다")
    void signup_success() {
        SignupRequest request = signupRequest("lion01", "Lion@Example.com", "password123", "password123");
        given(passwordEncoder.encode("password123")).willReturn("encoded-password");
        // 저장 요청으로 들어온 엔티티를 그대로 돌려줘서 실제 저장된 것처럼 동작하게 한다.
        given(userRepository.saveAndFlush(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.signup(request);

        // 리포지토리에 실제로 어떤 값이 넘어갔는지 꺼내서 검사한다.
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getPassword()).isEqualTo("encoded-password");
        assertThat(saved.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(response.loginId()).isEqualTo("lion01");
        assertThat(response.email()).isEqualTo("lion@example.com");
    }

    @Test
    @DisplayName("비밀번호 확인이 다르면 DB를 조회하지 않고 IllegalArgumentException이 발생한다")
    void signup_passwordMismatch() {
        SignupRequest request = signupRequest("lion01", "lion@example.com", "password123", "different123");

        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("비밀번호가 일치하지 않습니다.");
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("이미 사용 중인 아이디면 DuplicateException이 발생하고 저장하지 않는다")
    void signup_duplicateLoginId() {
        SignupRequest request = signupRequest("lion01", "lion@example.com", "password123", "password123");
        given(userRepository.existsByLoginId("lion01")).willReturn(true);

        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(DuplicateException.class)
                .hasMessage("이미 사용 중인 아이디입니다.");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("이메일은 대소문자를 무시하고 중복을 검사한다")
    void signup_duplicateEmail_caseInsensitive() {
        SignupRequest request = signupRequest("lion01", "LION@example.com", "password123", "password123");
        // 소문자로 바뀐 값으로 조회하는지 확인하기 위해 소문자 이메일에만 true를 돌려준다.
        given(userRepository.existsByEmail("lion@example.com")).willReturn(true);

        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(DuplicateException.class)
                .hasMessage("이미 사용 중인 이메일입니다.");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("사전 검사 후 동시 가입으로 유니크 제약을 위반하면 DuplicateException으로 변환한다")
    void signup_concurrentDuplicate() {
        SignupRequest request = signupRequest("lion01", "lion@example.com", "password123", "password123");
        given(passwordEncoder.encode(any())).willReturn("encoded-password");
        given(userRepository.saveAndFlush(any(User.class)))
                .willThrow(new DataIntegrityViolationException("uk_users_login_id"));

        assertThatThrownBy(() -> userService.signup(request))
                .isInstanceOf(DuplicateException.class)
                .hasMessage("이미 사용 중인 아이디 또는 이메일입니다.");
    }

    @Test
    @DisplayName("내 정보 조회 시 회원 정보를 반환한다")
    void getMyInfo_success() {
        User user = User.create("lion01", "lion@example.com", "encoded-password", "라이언");
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        UserResponse response = userService.getMyInfo(1L);

        assertThat(response.loginId()).isEqualTo("lion01");
        assertThat(response.name()).isEqualTo("라이언");
    }

    @Test
    @DisplayName("로그인 이후 회원 정보가 사라졌다면 NotFoundException이 발생한다")
    void getMyInfo_notFound() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getMyInfo(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("회원 정보를 찾을 수 없습니다.");
    }

    // ===== 정보 수정 =====

    @Test
    @DisplayName("정보 수정 시 이름·이메일·비밀번호를 한 번에 바꾸고, 이메일은 소문자로 저장한다")
    void updateMyInfo_changeAll() {
        User user = savedUser();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("password123", "encoded-password")).willReturn(true);
        given(userRepository.existsByEmail("new@example.com")).willReturn(false);
        given(passwordEncoder.matches("newpass456", "encoded-password")).willReturn(false);
        given(passwordEncoder.encode("newpass456")).willReturn("new-encoded-password");

        UserResponse response = userService.updateMyInfo(1L,
                updateRequest("password123", "새이름", "New@Example.com", "newpass456", "newpass456"));

        assertThat(user.getName()).isEqualTo("새이름");
        assertThat(user.getEmail()).isEqualTo("new@example.com");
        assertThat(user.getPassword()).isEqualTo("new-encoded-password");
        assertThat(response.email()).isEqualTo("new@example.com");
    }

    @Test
    @DisplayName("바꿀 항목이 하나도 없으면 DB를 조회하지 않고 거부한다")
    void updateMyInfo_noChanges() {
        assertThatThrownBy(() -> userService.updateMyInfo(1L, updateRequest("password123", null, null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("수정할 항목을 입력해 주세요.");
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("현재 비밀번호가 틀리면 아무것도 바꾸지 않는다")
    void updateMyInfo_wrongCurrentPassword() {
        User user = savedUser();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrong-password1", "encoded-password")).willReturn(false);

        assertThatThrownBy(() -> userService.updateMyInfo(1L,
                updateRequest("wrong-password1", "새이름", null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("현재 비밀번호가 일치하지 않습니다.");
        assertThat(user.getName()).isEqualTo("라이언");
    }

    @Test
    @DisplayName("다른 회원이 쓰는 이메일로 바꾸려 하면 DuplicateException이 발생한다")
    void updateMyInfo_duplicateEmail() {
        given(userRepository.findById(1L)).willReturn(Optional.of(savedUser()));
        given(passwordEncoder.matches("password123", "encoded-password")).willReturn(true);
        given(userRepository.existsByEmail("other@example.com")).willReturn(true);

        assertThatThrownBy(() -> userService.updateMyInfo(1L,
                updateRequest("password123", null, "other@example.com", null, null)))
                .isInstanceOf(DuplicateException.class)
                .hasMessage("이미 사용 중인 이메일입니다.");
    }

    @Test
    @DisplayName("지금 쓰는 이메일을 그대로 보내면 중복 검사를 하지 않는다")
    void updateMyInfo_sameEmail() {
        given(userRepository.findById(1L)).willReturn(Optional.of(savedUser()));
        given(passwordEncoder.matches("password123", "encoded-password")).willReturn(true);

        userService.updateMyInfo(1L, updateRequest("password123", null, "LION@example.com", null, null));

        verify(userRepository, never()).existsByEmail(any());
    }

    @Test
    @DisplayName("새 비밀번호와 확인 값이 다르면 거부한다")
    void updateMyInfo_newPasswordMismatch() {
        given(userRepository.findById(1L)).willReturn(Optional.of(savedUser()));
        given(passwordEncoder.matches("password123", "encoded-password")).willReturn(true);

        assertThatThrownBy(() -> userService.updateMyInfo(1L,
                updateRequest("password123", null, null, "newpass456", "different789")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("새 비밀번호가 일치하지 않습니다.");
    }

    @Test
    @DisplayName("새 비밀번호가 현재 비밀번호와 같으면 거부한다")
    void updateMyInfo_sameAsCurrentPassword() {
        given(userRepository.findById(1L)).willReturn(Optional.of(savedUser()));
        given(passwordEncoder.matches("password123", "encoded-password")).willReturn(true);

        assertThatThrownBy(() -> userService.updateMyInfo(1L,
                updateRequest("password123", null, null, "password123", "password123")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("현재 비밀번호와 다른 비밀번호를 입력해 주세요.");
    }

    // ===== 회원 탈퇴 =====

    @Test
    @DisplayName("비밀번호가 맞으면 회원 상태를 DELETED로 바꾼다")
    void withdraw_success() {
        User user = savedUser();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("password123", "encoded-password")).willReturn(true);

        userService.withdraw(1L, "password123");

        assertThat(user.getStatus()).isEqualTo(UserStatus.DELETED);
    }

    @Test
    @DisplayName("비밀번호가 틀리면 탈퇴하지 않는다")
    void withdraw_wrongPassword() {
        User user = savedUser();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrong-password1", "encoded-password")).willReturn(false);

        assertThatThrownBy(() -> userService.withdraw(1L, "wrong-password1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("현재 비밀번호가 일치하지 않습니다.");
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    /** DB에 저장되어 있는 회원을 흉내 낸다. 비밀번호 해시는 "encoded-password"로 고정한다. */
    private User savedUser() {
        return User.create("lion01", "lion@example.com", "encoded-password", "라이언");
    }

    private UpdateUserRequest updateRequest(String currentPassword, String name, String email,
                                            String newPassword, String newPasswordConfirm) {
        return new UpdateUserRequest(currentPassword, name, email, newPassword, newPasswordConfirm);
    }

    private SignupRequest signupRequest(String loginId, String email, String password, String passwordConfirm) {
        return new SignupRequest(loginId, email, password, passwordConfirm, "라이언");
    }
}
