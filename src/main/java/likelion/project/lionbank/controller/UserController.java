package likelion.project.lionbank.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.security.CustomUserDetails;
import likelion.project.lionbank.security.SessionLogoutHandler;
import likelion.project.lionbank.dto.SignupRequest;
import likelion.project.lionbank.dto.UpdateUserRequest;
import likelion.project.lionbank.dto.UserResponse;
import likelion.project.lionbank.dto.WithdrawRequest;
import likelion.project.lionbank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 회원 API. 응답은 팀 공통 형식인 ApiResponse로 감싼다.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final SessionLogoutHandler sessionLogoutHandler;

    /**
     * 회원가입. 로그인 없이 호출할 수 있다.
     *
     * @return 201 Created + { success: true, data: 회원 정보 }.
     *         입력 오류 400(VALIDATION_ERROR, BAD_REQUEST), 아이디·이메일 중복 409(DUPLICATE)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> signup(@Valid @RequestBody SignupRequest request) {
        UserResponse response = userService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    /**
     * 로그인한 회원 정보 조회.
     *
     * <p>React는 앱을 처음 열 때 이 API를 호출해 로그인 상태를 확인할 수 있다. (200이면 로그인, 401이면 비로그인)
     * 로그인하지 않은 요청은 컨트롤러에 도달하기 전에 Security가 401로 막으므로 {@code loginUser}는 항상 존재한다.
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<UserResponse>> getMyInfo(@AuthenticationPrincipal CustomUserDetails loginUser) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getMyInfo(loginUser.getUserId())));
    }

    /**
     * 로그인한 회원 정보 수정. 이름·이메일·비밀번호 중 보낸 항목만 바꾼다.
     *
     * @return 200 + 수정된 회원 정보.
     *         형식 오류 400(VALIDATION_ERROR), 현재 비밀번호 틀림·새 비밀번호 불일치·수정 항목 없음 400(BAD_REQUEST),
     *         이메일 중복 409(DUPLICATE)
     */
    @PatchMapping("/info")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyInfo(@AuthenticationPrincipal CustomUserDetails loginUser,
                                                                  @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(userService.updateMyInfo(loginUser.getUserId(), request)));
    }

    /**
     * 회원 탈퇴. 비밀번호와 탈퇴 가능 조건을 확인한 뒤, 잔액 0원 계좌·활성 구독을 해지하고
     * 회원 상태를 DELETED로 바꾼 다음 바로 로그아웃시킨다.
     *
     * <p>DELETE 요청이지만 비밀번호를 본문(JSON)으로 받는다. 비밀번호를 URL에 넣으면 서버 로그나
     * 브라우저 기록에 남을 수 있기 때문이다. (axios: {@code axios.delete(url, { data: { password } })})
     *
     * <p>탈퇴가 거부되면(400·409) 예외가 여기까지 올라와 아래 로그아웃 줄이 실행되지 않으므로 세션은 유지된다.
     * 사용자는 로그인 상태 그대로 잔액을 옮기는 등 조건을 정리한 뒤 다시 시도할 수 있다.
     *
     * @return 200 + { success: true }. 비밀번호 틀림 400(BAD_REQUEST), 비밀번호 미입력 400(VALIDATION_ERROR),
     *         잔액이 남은 계좌·납부 중인 할부가 있음 409(CONFLICT)
     */
    @DeleteMapping("/info")
    public ResponseEntity<ApiResponse<Void>> withdraw(@AuthenticationPrincipal CustomUserDetails loginUser,
                                                      @Valid @RequestBody WithdrawRequest withdrawRequest,
                                                      HttpServletRequest request,
                                                      HttpServletResponse response) {
        userService.withdraw(loginUser.getUserId(), withdrawRequest.password());
        // 세션이 남아 있으면 탈퇴한 회원이 계속 API를 호출할 수 있으므로 즉시 세션을 끝낸다.
        // (서비스의 트랜잭션은 이미 커밋된 뒤라, 로그아웃 처리 중 문제가 생겨도 탈퇴는 유지된다)
        sessionLogoutHandler.logout(request, response);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}