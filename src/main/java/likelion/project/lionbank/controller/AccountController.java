package likelion.project.lionbank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.*;
import likelion.project.lionbank.service.AccountService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "계좌", description = "계좌 생성/수정/삭제/조회 + 송금")
@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // 계좌 생성
    @Operation(summary = "계좌 생성", description = "계좌를 생성합니다.")
    @PostMapping
    public ApiResponse<Long> createAccount(@AuthenticationPrincipal UserDetails user,
                                           @Valid @RequestBody AccountCreateRequest req){
        return ApiResponse.ok(accountService.createAccount(user.getUsername(), req));
    }

    // 계좌 목록 조회
    @Operation(summary = "계좌 목록 조회", description = "보유한 계좌를 확인합니다.")
    @GetMapping
    public ApiResponse<List<AccountListResponse>> getAccountList(@AuthenticationPrincipal UserDetails user){
        return ApiResponse.ok(accountService.getAccountList(user.getUsername()));
    }

    // 계좌 삭제
    @Operation(summary = "계좌 삭제", description = "계좌를 삭제합니다.")
    @DeleteMapping("/{accountId}")
    public ApiResponse<Long> deleteAccount(@PathVariable Long accountId,
                                           @AuthenticationPrincipal UserDetails user){
        accountService.deleteAccount(accountId, user.getUsername());
        return ApiResponse.ok(null);
    }

    // 계좌 상세 조회
    @Operation(summary = "계좌 상세 조회", description = "계좌의 상세 정보를 확인합니다.")
    @GetMapping("/{accountId}")
    public ApiResponse<AccountDetailResponse> getAccountInfo(@PathVariable Long accountId,
                                                             @AuthenticationPrincipal UserDetails user){
        return ApiResponse.ok(accountService.getAccountInfo(accountId, user.getUsername()));
    }

    // 계좌 정보 수정
    @Operation(summary = "계좌 정보 수정", description = "계좌명을 수정합니다.")
    @PostMapping("/{accountId}")
    public ApiResponse<Long> updateAccount(@PathVariable Long accountId,
                                           @Valid @RequestBody AccountUpdateRequest req,
                                           @AuthenticationPrincipal UserDetails user){
        accountService.updateAccount(accountId, user.getUsername(), req);
        return ApiResponse.ok(null);
    }

    // 송금
    @Operation(summary = "송금", description = "다른 계좌로 송금합니다.")
    @PostMapping("/{accountId}/transfer")
    public ApiResponse<String> transfer(@PathVariable Long accountId,
                                      @Valid @RequestBody TransferRequest req,
                                      @AuthenticationPrincipal UserDetails user){
        return ApiResponse.ok(accountService.transfer(accountId, user.getUsername(), req));
    }

}
