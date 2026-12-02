package likelion.project.lionbank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import likelion.project.lionbank.dto.SubscriptionRequest;
import likelion.project.lionbank.dto.SubscriptionResponse;
import likelion.project.lionbank.dto.SubscriptionUpdateRequest;
import likelion.project.lionbank.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import likelion.project.lionbank.common.ApiResponse;

import java.util.List;

@Tag(name = "정기 구독", description = "정기 구독 생성/수정/삭제/조회")
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    // Subscription 생성 endpoint
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "정기 구독 생성")
    @PostMapping
    public ApiResponse<Long> createSubscription(@Valid @RequestBody SubscriptionRequest req,
                                                @AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(subscriptionService.create(req, user.getUsername()));
    }

    // Subscription 수정 endpoint
    @Operation(summary = "정기 구독 수정", description = "보낸 필드만 수정하므로, 수정하지 않을 필드는 불필요")
    @PatchMapping("/{subscriptionId}")
    public ApiResponse<Void> updateSubscription(@Valid @RequestBody SubscriptionUpdateRequest req,
                                                @PathVariable Long subscriptionId,
                                                @AuthenticationPrincipal UserDetails user) {
        subscriptionService.update(subscriptionId, req, user.getUsername());
        return ApiResponse.ok(null);
    }

    // Subscription 삭제 endpoint
    @Operation(summary = "정기 구독 삭제", description = "Soft Delete로 status만 DELETED로 변경")
    @DeleteMapping("/{subscriptionId}")
    public ApiResponse<Void> deleteSubscription(@PathVariable Long subscriptionId,
                                                @AuthenticationPrincipal UserDetails user) {
        subscriptionService.delete(subscriptionId, user.getUsername());
        return ApiResponse.ok(null);
    }

    // Subscription 목록 조회 endpoint
    @Operation(summary = "정기 구독 목록 조회")
    @GetMapping
    public ApiResponse<List<SubscriptionResponse>> getSubscriptions(@AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(subscriptionService.getList(user.getUsername()));
    }
}
