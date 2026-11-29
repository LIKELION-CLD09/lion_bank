package likelion.project.lionbank.user.controller;

import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.user.dto.SignupRequest;
import likelion.project.lionbank.user.dto.UserResponse;
import likelion.project.lionbank.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 회원 API. 응답은 팀 공통 형식인 ApiResponse로 감싼다.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 회원가입.
     *
     * @return 201 Created + { success: true, data: 회원 정보 }.
     *         입력 오류 400(VALIDATION_ERROR, BAD_REQUEST), 아이디·이메일 중복 409(DUPLICATE)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> signup(@Valid @RequestBody SignupRequest request) {
        UserResponse response = userService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }
}