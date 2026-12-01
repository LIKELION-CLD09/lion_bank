package likelion.project.lionbank.controller;

import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.InstallmentRequest;
import likelion.project.lionbank.dto.InstallmentResponse;
import likelion.project.lionbank.dto.InstallmentUpdateRequest;
import likelion.project.lionbank.service.InstallmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/installments")
@RequiredArgsConstructor
public class InstallmentController {

    private final InstallmentService installmentService;

    // Installment 생성 endpoint
    @PostMapping
    public ApiResponse<Long> createInstallment(@Valid @RequestBody InstallmentRequest req,
                                               @AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(installmentService.create(req, user.getUsername()));
    }

    // Installment 수정 endpoint
    @PatchMapping("/{installmentId}")
    public ApiResponse<Void> updateInstallment(@Valid @RequestBody InstallmentUpdateRequest req,
                                               @PathVariable Long installmentId,
                                               @AuthenticationPrincipal UserDetails user) {
        installmentService.update(installmentId, req, user.getUsername());
        return ApiResponse.ok(null);
    }

    // Installment 삭제 endpoint
    @DeleteMapping("/{installmentId}")
    public ApiResponse<Void> deleteInstallment(@PathVariable Long installmentId,
                                               @AuthenticationPrincipal UserDetails user){
        installmentService.delete(installmentId, user.getUsername());
        return ApiResponse.ok(null);
    }

    // Installment 목록 조회 endpoint
    @GetMapping
    public ApiResponse<List<InstallmentResponse>> getInstallments(@AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(installmentService.getList(user.getUsername()));
    }
}
