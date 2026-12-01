package likelion.project.lionbank.service;

import likelion.project.lionbank.common.exception.ForbiddenException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Installment;
import likelion.project.lionbank.dto.InstallmentRequest;
import likelion.project.lionbank.repository.InstallmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.UserRepository;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.User;

@Service
@RequiredArgsConstructor
public class InstallmentService {

    private final InstallmentRepository installmentRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    // Installment 생성 메서드
    @Transactional
    public long create(InstallmentRequest req, String username) {
        if (req.getInstallmentMonths() <= req.getPaidInstallments()) {
            throw new IllegalArgumentException("납부 완료 회차가 전체 할부 개월 수 이상입니다.");
        }
        Account account = checkAccount(req.getAccountId(), username);
        Installment installment = Installment.builder()
                .account(account)
                .productName(req.getProductName())
                .totalAmount(req.getTotalAmount())
                .installmentMonths(req.getInstallmentMonths())
                .billingAnchorDate(req.getBillingAnchorDate())
                .paidInstallments(req.getPaidInstallments())
                .build();
        return installmentRepository.save(installment).getId();
    }

    // 본인의 계좌인지, ACTIVE 상태의 존재하는 계좌인지 확인하는 메서드
    private Account checkAccount(long accountId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if (!account.getUser().getId().equals(user.getId())) throw new ForbiddenException("본인 계좌가 아닙니다.");
        if (!"ACTIVE".equals(account.getStatus())) throw new IllegalArgumentException("활성화되지 않은 계좌입니다.");
        return account;
    }
}
