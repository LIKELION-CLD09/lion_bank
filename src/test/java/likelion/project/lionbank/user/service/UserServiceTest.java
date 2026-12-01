package likelion.project.lionbank.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.user.domain.User;
import likelion.project.lionbank.user.domain.UserStatus;
import likelion.project.lionbank.user.dto.SignupRequest;
import likelion.project.lionbank.user.dto.UserResponse;
import likelion.project.lionbank.user.repository.UserRepository;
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

    private SignupRequest signupRequest(String loginId, String email, String password, String passwordConfirm) {
        return new SignupRequest(loginId, email, password, passwordConfirm, "라이언");
    }
}
