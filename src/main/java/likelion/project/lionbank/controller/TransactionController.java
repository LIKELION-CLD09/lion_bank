package likelion.project.lionbank.controller;

import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.PageResponse;
import likelion.project.lionbank.dto.TransactionItem;
import likelion.project.lionbank.dto.TransactionResponse;
import likelion.project.lionbank.service.TransactionService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account_transactions")
@AllArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ApiResponse<PageResponse<TransactionItem>> getTransactionList(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long accountId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable){
        return ApiResponse.ok(transactionService.getTransactionList(
                user.getUsername(), keyword, accountId, pageable));
    }


    @GetMapping("/{transactionId}")
    public ApiResponse<TransactionResponse> getTransactionInfo(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) Long transactionId){
        return ApiResponse.ok(transactionService.getTransactionInfo(user.getUsername(), transactionId));
    }

}
