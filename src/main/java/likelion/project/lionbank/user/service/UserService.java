package likelion.project.lionbank.user.service;

import java.util.Locale;
import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.user.domain.User;
import likelion.project.lionbank.user.dto.SignupRequest;
import likelion.project.lionbank.user.dto.UpdateUserRequest;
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
 * (DuplicateException → 409, NotFoundException → 404, IllegalArgumentException → 400)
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

        String email = normalizeEmail(request.email());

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
        return UserResponse.from(findUser(userId));
    }

    /**
     * 회원 정보를 수정한다. 요청에 들어온 항목만 바꾸고, 나머지는 그대로 둔다.
     *
     * <p>현재 비밀번호를 먼저 확인한 뒤 변경한다. 중간에 하나라도 실패하면 예외로 트랜잭션이 롤백되어
     * 일부 항목만 바뀌는 일은 없다.
     *
     * <p>세션의 CustomUserDetails는 로그인 시점의 이름을 가지고 있으므로, 최신 정보는 {@link #getMyInfo}로 조회한다.
     * 비밀번호를 바꿔도 현재 세션은 유지된다.
     *
     * @return 수정된 회원 정보
     * @throws IllegalArgumentException 수정할 항목이 없거나, 현재 비밀번호가 틀리거나, 새 비밀번호 확인이 다른 경우
     * @throws DuplicateException       다른 회원이 이미 사용 중인 이메일로 바꾸려는 경우
     */
    @Transactional
    public UserResponse updateMyInfo(Long userId, UpdateUserRequest request) {
        if (request.hasNoChanges()) {
            throw new IllegalArgumentException("수정할 항목을 입력해 주세요.");
        }

        User user = findUser(userId);
        verifyPassword(user, request.currentPassword());

        if (request.name() != null) {
            user.changeName(request.name().trim());
        }
        if (request.email() != null) {
            changeEmail(user, request.email());
        }
        if (request.isPasswordChangeRequested()) {
            changePassword(user, request.newPassword(), request.newPasswordConfirm());
        }

        try {
            // 변경 감지로 미뤄진 UPDATE를 즉시 실행해, 이메일 유니크 제약 위반을 여기서 잡는다.
            userRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // changeEmail의 중복 검사를 통과한 뒤, 그사이 다른 회원이 같은 이메일로 먼저 바꾼 경우
            throw new DuplicateException("이미 사용 중인 이메일입니다.");
        }
        return UserResponse.from(user);
    }

    /**
     * 회원 탈퇴. 비밀번호를 확인한 뒤 회원 상태를 DELETED로 바꾼다.
     *
     * <p>계좌·거래 내역이 회원을 참조하므로 행을 지우지 않는다(소프트 삭제).
     * 탈퇴한 회원은 로그인할 수 없고, 아이디·이메일은 유니크 제약 때문에 재사용할 수 없다.
     * 세션 종료는 컨트롤러에서 처리한다.
     *
     * @throws IllegalArgumentException 비밀번호가 틀린 경우
     */
    @Transactional
    public void withdraw(Long userId, String password) {
        User user = findUser(userId);
        verifyPassword(user, password);

        // TODO(담당자): 계좌·구독·할부 기능 구현 후 탈퇴 가능 조건 검사 추가
        //  예) 잔액이 남은 계좌, 진행 중인 할부가 있으면 탈퇴 불가. 활성 구독은 함께 해지 처리.

        user.withdraw();
    }

    private void changeEmail(User user, String rawEmail) {
        String email = normalizeEmail(rawEmail);
        // 지금 쓰는 이메일과 같으면 바꿀 필요가 없다. 중복 검사를 하면 자기 자신과 겹쳐 오류가 나므로 건너뛴다.
        if (email.equals(user.getEmail())) {
            return;
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateException("이미 사용 중인 이메일입니다.");
        }
        user.changeEmail(email);
    }

    private void changePassword(User user, String newPassword, String newPasswordConfirm) {
        // 둘 중 하나만 보냈거나 서로 다르면 거부한다.
        if (newPassword == null || !newPassword.equals(newPasswordConfirm)) {
            throw new IllegalArgumentException("새 비밀번호가 일치하지 않습니다.");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호와 다른 비밀번호를 입력해 주세요.");
        }
        user.changePassword(passwordEncoder.encode(newPassword));
    }

    /** 본인 확인. 정보 수정·탈퇴처럼 계정을 바꾸는 작업 전에 호출한다. */
    private void verifyPassword(User user, String rawPassword) {
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("회원 정보를 찾을 수 없습니다."));
    }

    /** 대소문자만 다른 이메일로 중복 가입·변경하지 못하도록 소문자로 맞춘다. */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
