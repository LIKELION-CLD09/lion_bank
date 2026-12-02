package likelion.project.lionbank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.PageResponse;
import likelion.project.lionbank.dto.TransactionItem;
import likelion.project.lionbank.dto.TransactionResponse;
import likelion.project.lionbank.service.TransactionService;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "거래내역", description = "거래내역 목록/상세 조회")
@RestController
@RequestMapping("/api/account_transactions")
@AllArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // 거래내역 목록
    @Operation(summary = "거래내역 목록", description = "거래내역 목록을 조회합니다.")
    @GetMapping
    public ApiResponse<PageResponse<TransactionItem>> getTransactionList(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long accountId,
            @ParameterObject
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable){
        return ApiResponse.ok(transactionService.getTransactionList(
                user.getUsername(), keyword, accountId, pageable));
    }

    // 거래내역 상세조회
    @Operation(summary = "거래내역 상세조회", description = "거래내역을 상세조회합니다.")
    @GetMapping("/{transactionId}")
    public ApiResponse<TransactionResponse> getTransactionInfo(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long transactionId){
        return ApiResponse.ok(transactionService.getTransactionInfo(user.getUsername(), transactionId));
    }

}
