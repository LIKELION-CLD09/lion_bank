
package likelion.project.lionbank.controller;

import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.DepositRequest;
import likelion.project.lionbank.dto.WithdrawalRequest;
import likelion.project.lionbank.security.CustomUserDetails;
import likelion.project.lionbank.transaction.service.AccountTransactionService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class DepositWithdrawalController {

    private final AccountTransactionService transactionService;

    // 입금 API
    @PostMapping("/{accountId}/deposit")
    public ApiResponse<Void> deposit(
            @PathVariable Long accountId,
            @Valid @RequestBody DepositRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        transactionService.deposit(
                user.getUserId(),
                accountId,
                request.getAmount(),
                request.getMemo()
        );

        return ApiResponse.ok(null);
    }

    // 출금 API
    @PostMapping("/{accountId}/withdraw")
    public ApiResponse<Void> withdraw(
            @PathVariable Long accountId,
            @Valid @RequestBody WithdrawalRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        transactionService.withdraw(
                user.getUserId(),
                accountId,
                request.getAmount(),
                request.getMemo()
        );

        return ApiResponse.ok(null);
    }
}
