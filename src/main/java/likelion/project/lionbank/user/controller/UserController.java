package likelion.project.lionbank.user.controller;

import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.security.CustomUserDetails;
import likelion.project.lionbank.user.dto.SignupRequest;
import likelion.project.lionbank.user.dto.UpdateUserRequest;
import likelion.project.lionbank.user.dto.UserResponse;
import likelion.project.lionbank.user.service.UserService;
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
}