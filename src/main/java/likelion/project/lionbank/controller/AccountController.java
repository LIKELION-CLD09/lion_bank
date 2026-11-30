package likelion.project.lionbank.controller;

import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.AccountListResponse;
import likelion.project.lionbank.dto.AccountRequest;
import likelion.project.lionbank.dto.AccountDetailResponse;
import likelion.project.lionbank.dto.DepositWithdrawRequest;
import likelion.project.lionbank.service.AccountService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // 계좌 생성
    @PostMapping
    public ApiResponse<Long> createAccount(@AuthenticationPrincipal UserDetails user,
                                           @Valid @RequestBody AccountRequest req){
        return ApiResponse.ok(accountService.createAccount(user.getUsername(), req));
    }

    // 계좌 목록 조회
    @GetMapping
    public ApiResponse<List<AccountListResponse>> getAccountList(@AuthenticationPrincipal UserDetails user){
        return ApiResponse.ok(accountService.getAccountList(user.getUsername()));
    }

    // 계좌 삭제
    @DeleteMapping("/{accountId}")
    public ApiResponse<Long> deleteAccount(@PathVariable Long accountId,
                                           @AuthenticationPrincipal UserDetails user){
        accountService.deleteAccount(accountId, user.getUsername());
        return ApiResponse.ok(null);
    }

    // 계좌 상세 조회
    @GetMapping("/{accountId}")
    public ApiResponse<AccountDetailResponse> getAccountInfo(@PathVariable Long accountId){
        return ApiResponse.ok(accountService.getAccountInfo(accountId));
    }

    // 가상 입금
    @PostMapping("/{accountId}/deposit")
    public ApiResponse<Long> deposit(@PathVariable Long accountId,
                                     @AuthenticationPrincipal UserDetails user,
                                     @Valid @RequestBody DepositWithdrawRequest req){
        accountService.deposit(accountId, user.getUsername(), req);
        return ApiResponse.ok(null);
    }

}
