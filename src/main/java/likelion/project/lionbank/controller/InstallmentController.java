package likelion.project.lionbank.controller;

import jakarta.validation.Valid;
import likelion.project.lionbank.common.ApiResponse;
import likelion.project.lionbank.dto.InstallmentRequest;
import likelion.project.lionbank.service.InstallmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
