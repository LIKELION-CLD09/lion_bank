package likelion.project.lionbank.user.service;

import java.util.Locale;
import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.user.domain.User;
import likelion.project.lionbank.user.dto.SignupRequest;
import likelion.project.lionbank.user.dto.UserResponse;
import likelion.project.lionbank.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 관련 비즈니스 로직.
 *
 * <p>예외는 팀 공통 GlobalExceptionHandler가 ApiResponse 실패 응답으로 바꾼다.
 * (DuplicateException → 409, IllegalArgumentException → 400)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // 조회 메서드가 기본. 변경 메서드에만 @Transactional을 따로 붙인다.
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 회원가입을 처리한다.
     *
     * <p>입력값 형식은 컨트롤러의 {@code @Valid}에서 검증을 마친 상태로 호출해야 한다.
     *
     * @return 생성된 회원 정보
     * @throws IllegalArgumentException 비밀번호 확인이 일치하지 않는 경우
     * @throws DuplicateException       아이디 또는 이메일이 이미 사용 중인 경우
     */
    @Transactional
    public UserResponse signup(SignupRequest request) {
        if (!request.isPasswordMatched()) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        // 대소문자만 다른 이메일로 중복 가입하지 못하도록 소문자로 맞춰서 검사·저장한다.
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByLoginId(request.loginId())) {
            throw new DuplicateException("이미 사용 중인 아이디입니다.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateException("이미 사용 중인 이메일입니다.");
        }

        User user = User.create(
                request.loginId(),
                email,
                passwordEncoder.encode(request.password()),
                request.name().trim()
        );

        try {
            // save()는 INSERT를 커밋 시점까지 미룰 수 있어, 제약 위반을 여기서 잡으려고 즉시 flush한다.
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            // 위의 중복 검사와 저장 사이에 같은 값으로 동시에 가입하면 DB 유니크 제약에서 걸린다.
            throw new DuplicateException("이미 사용 중인 아이디 또는 이메일입니다.");
        }
    }

    /**
     * 로그인한 회원의 최신 정보를 조회한다.
     *
     * <p>세션에 저장된 정보는 로그인 시점의 값이라, 이름·이메일 등은 매번 DB에서 다시 읽는다.
     *
     * @param userId 세션의 CustomUserDetails에서 꺼낸 회원 ID
     * @throws NotFoundException 로그인 이후 회원 정보가 삭제된 경우
     */
    public UserResponse getMyInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("회원 정보를 찾을 수 없습니다."));
        return UserResponse.from(user);
    }
}