package likelion.project.lionbank.service;

import java.util.List;
import java.util.Locale;
import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.common.InstallmentStatus;
import likelion.project.lionbank.common.SubscriptionStatus;
import likelion.project.lionbank.common.exception.ConflictException;
import likelion.project.lionbank.common.exception.DuplicateException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.dto.SignupRequest;
import likelion.project.lionbank.dto.UpdateUserRequest;
import likelion.project.lionbank.dto.UserResponse;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.InstallmentRepository;
import likelion.project.lionbank.repository.SubscriptionRepository;
import likelion.project.lionbank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 관련 비즈니스 로직.
 *
 * <p>예외는 팀 공통 GlobalExceptionHandler가 ApiResponse 실패 응답으로 바꾼다.
 * (DuplicateException·ConflictException → 409, NotFoundException → 404, IllegalArgumentException → 400)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // 조회 메서드가 기본. 변경 메서드에만 @Transactional을 따로 붙인다.
public class UserService {

    /**
     * 탈퇴 시 검사·해지 대상이 되는 "아직 열려 있는" 계좌 상태.
     *
     * <p>FREEZED(정지) 계좌도 돈이 들어 있을 수 있으므로 ACTIVE와 함께 검사한다.
     * 이미 DELETED인 계좌는 해지가 끝난 것이라 제외한다.
     */
    private static final List<AccountStatus> OPEN_ACCOUNT_STATUSES =
            List.of(AccountStatus.ACTIVE, AccountStatus.FREEZED);

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final InstallmentRepository installmentRepository;
    private final SubscriptionRepository subscriptionRepository;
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
     * 회원 탈퇴. 비밀번호를 확인하고 탈퇴 가능 조건을 검사한 뒤, 계좌·구독을 정리하고 회원 상태를 DELETED로 바꾼다.
     *
     * <p>처리 순서
     * <ol>
     *   <li>비밀번호 확인 (본인 확인 전에는 계좌 상태 같은 정보를 알려 주지 않기 위해 가장 먼저 한다)</li>
     *   <li>탈퇴 불가 조건 검사: 잔액이 남은 계좌, 납부 중(ACTIVE)인 할부</li>
     *   <li>잔액 0원인 열린 계좌(ACTIVE·FREEZED)를 DELETED로 해지</li>
     *   <li>활성 구독을 DELETED로 해지</li>
     *   <li>회원 상태를 DELETED로 변경</li>
     * </ol>
     *
     * <p>메서드 전체가 하나의 트랜잭션이라, 중간에 예외가 나면 계좌·구독 해지까지 모두 롤백된다.
     * 계좌·구독·회원 모두 행을 지우지 않고 상태만 바꾼다(소프트 삭제). 거래 내역이 이들을 참조하기 때문이다.
     * 탈퇴한 회원은 로그인할 수 없고, 아이디·이메일은 유니크 제약 때문에 재사용할 수 없다.
     * 세션 종료는 컨트롤러에서 처리한다.
     *
     * @throws IllegalArgumentException 비밀번호가 틀린 경우
     * @throws ConflictException        잔액이 남은 계좌나 납부 중인 할부가 있는 경우
     */
    @Transactional
    public void withdraw(Long userId, String password) {
        User user = findUser(userId);
        verifyPassword(user, password);

        // 열린 계좌를 비관적 락(SELECT ... FOR UPDATE)으로 읽는다.
        // 잔액 확인과 해지 사이에 입금·송금이 끼어들어 "잔액이 있는 채로 해지"되는 일을 막기 위해서다.
        List<Account> openAccounts =
                accountRepository.findAllForUpdateByUserIdAndStatusIn(userId, OPEN_ACCOUNT_STATUSES);

        // 상태를 바꾸기 전에 막아야 할 조건부터 모두 검사한다. (검사 → 변경 순서를 지켜야 읽기 쉽다)
        validateWithdrawable(userId, openAccounts);

        closeAccounts(openAccounts);
        cancelActiveSubscriptions(userId);

        user.withdraw();
    }

    /**
     * 탈퇴를 막아야 하는 조건이 있으면 ConflictException을 던진다.
     *
     * <p>사용자가 무엇을 정리해야 하는지 알 수 있도록 원인별로 다른 메시지를 준다.
     * 잔액 검사를 먼저 하는 이유: 잔액은 사용자가 바로 옮길 수 있지만, 할부는 다 낼 때까지 기다려야 하므로
     * 해결하기 쉬운 쪽부터 알려 준다.
     */
    private void validateWithdrawable(Long userId, List<Account> openAccounts) {
        // balance는 nullable=false 컬럼이라 null 검사 없이 비교한다.
        boolean hasRemainingBalance = openAccounts.stream()
                .anyMatch(account -> account.getBalance() > 0);
        if (hasRemainingBalance) {
            throw new ConflictException("잔액이 남아 있는 계좌가 있어 탈퇴할 수 없습니다. 잔액을 모두 옮긴 뒤 다시 시도해 주세요.");
        }

        // 할부는 계좌에 연결되어 있으므로 "이 회원의 계좌에 걸린 ACTIVE 할부"가 하나라도 있는지 본다.
        // 이미 해지된 계좌에 남은 ACTIVE 할부도 납부 의무가 끝나지 않은 것이라 함께 막는다.
        if (installmentRepository.existsByAccountUserIdAndStatus(userId, InstallmentStatus.ACTIVE)) {
            throw new ConflictException("납부 중인 할부가 있어 탈퇴할 수 없습니다. 할부가 끝난 뒤 다시 시도해 주세요.");
        }
    }

    /**
     * 잔액이 0원인 열린 계좌를 모두 해지(DELETED)한다.
     *
     * <p>validateWithdrawable을 통과했으므로 여기 들어온 계좌는 모두 잔액이 0원이다.
     * 변경 감지로 트랜잭션 커밋 시 UPDATE가 실행되므로 save()를 다시 호출하지 않는다.
     */
    private void closeAccounts(List<Account> openAccounts) {
        // Account에는 별도의 해지 메서드가 없어, 다른 서비스와 같은 방식으로 setter를 쓴다.
        openAccounts.forEach(account -> account.setStatus(AccountStatus.DELETED));
    }

    /**
     * 이 회원의 계좌에 걸린 활성 구독을 모두 해지(DELETED)한다.
     *
     * <p>SubscriptionService.delete()는 구독 하나씩, 로그인 아이디로 본인 확인을 하는 API용 메서드라
     * 여기서는 쓰지 않고 같은 방식(상태를 DELETED로 변경)으로 직접 처리한다.
     * 벌크 UPDATE 쿼리 대신 변경 감지를 쓰는 이유: 벌크 쿼리는 @UpdateTimestamp(updatedAt)가 갱신되지 않는다.
     */
    private void cancelActiveSubscriptions(Long userId) {
        subscriptionRepository.findByAccountUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .forEach(subscription -> subscription.setStatus(SubscriptionStatus.DELETED));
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