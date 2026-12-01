package likelion.project.lionbank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.InstallmentRequest;
import likelion.project.lionbank.dto.InstallmentResponse;
import likelion.project.lionbank.dto.InstallmentUpdateRequest;
import likelion.project.lionbank.service.InstallmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "할부", description = "할부 생성/수정/삭제/조회")
@RestController
@RequestMapping("/api/installments")
@RequiredArgsConstructor
public class InstallmentController {

    private final InstallmentService installmentService;

    // Installment 생성 endpoint
    @Operation(summary = "할부 생성")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ApiResponse<Long> createInstallment(@Valid @RequestBody InstallmentRequest req,
                                               @AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(installmentService.create(req, user.getUsername()));
    }

    // Installment 수정 endpoint
    @Operation(summary = "할부 수정", description = "보낸 필드만 수정하므로, 수정하지 않을 필드는 불필요. 마지막 회차까지 납부하면 COMPLETED, 회차를 되돌리면 ACTIVE로 자동 변경")
    @PatchMapping("/{installmentId}")
    public ApiResponse<Void> updateInstallment(@Valid @RequestBody InstallmentUpdateRequest req,
                                               @PathVariable Long installmentId,
                                               @AuthenticationPrincipal UserDetails user) {
        installmentService.update(installmentId, req, user.getUsername());
        return ApiResponse.ok(null);
    }

    // Installment 삭제 endpoint
    @Operation(summary = "할부 삭제", description = "Soft Delete로 status만 DELETED로 변경")
    @DeleteMapping("/{installmentId}")
    public ApiResponse<Void> deleteInstallment(@PathVariable Long installmentId,
                                               @AuthenticationPrincipal UserDetails user){
        installmentService.delete(installmentId, user.getUsername());
        return ApiResponse.ok(null);
    }

    // Installment 목록 조회 endpoint
    @Operation(summary = "할부 목록 조회", description = "납부 중(ACTIVE)과 납부 완료(COMPLETED) 할부를 함께 조회")
    @GetMapping
    public ApiResponse<List<InstallmentResponse>> getInstallments(@AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(installmentService.getList(user.getUsername()));
    }
}
