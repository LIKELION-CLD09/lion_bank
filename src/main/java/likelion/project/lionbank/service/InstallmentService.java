package likelion.project.lionbank.service;

import likelion.project.lionbank.common.InstallmentStatus;
import likelion.project.lionbank.common.exception.ForbiddenException;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Installment;
import likelion.project.lionbank.dto.InstallmentRequest;
import likelion.project.lionbank.dto.InstallmentResponse;
import likelion.project.lionbank.dto.InstallmentUpdateRequest;
import likelion.project.lionbank.repository.InstallmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.UserRepository;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.common.AccountStatus;

import java.util.List;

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

    // Installment 수정 메서드
    @Transactional
    public void update(long installmentId, InstallmentUpdateRequest req, String username) {
        Installment installment = checkInstallment(installmentId, username);
        // 부분 수정 메서드이기 때문에 최종 값 기준으로 검증
        int months = req.getInstallmentMonths() != null ? req.getInstallmentMonths() : installment.getInstallmentMonths();
        int paid = req.getPaidInstallments() != null ? req.getPaidInstallments() : installment.getPaidInstallments();
        if (months < paid) {
            throw new IllegalArgumentException("납부 완료 회차가 전체 할부 개월 수 초과입니다.");
        }
        if (req.getAccountId() != null) {
            installment.setAccount(checkAccount(req.getAccountId(), username));
        }
        if (req.getProductName() != null) {
            installment.setProductName(req.getProductName());
        }
        if (req.getTotalAmount() != null) {
            installment.setTotalAmount(req.getTotalAmount());
        }
        if (req.getInstallmentMonths() != null) {
            installment.setInstallmentMonths(req.getInstallmentMonths());
        }
        if (req.getBillingAnchorDate() != null) {
            installment.setBillingAnchorDate(req.getBillingAnchorDate());
        }
        if (req.getPaidInstallments() != null) {
            installment.setPaidInstallments(req.getPaidInstallments());
        }
        installment.setStatus(months == paid ? InstallmentStatus.COMPLETED : InstallmentStatus.ACTIVE);
    }

    // Installment 삭제 메서드
    @Transactional
    public void delete(long installmentId, String username) {
        checkInstallment(installmentId, username).setStatus(InstallmentStatus.DELETED);
    }

    // Installment 목록 조회 메서드
    @Transactional(readOnly = true)
    public List<InstallmentResponse> getList(String username) {
        return installmentRepository.findByAccountUserUsernameAndStatusIn(username, List.of(InstallmentStatus.ACTIVE, InstallmentStatus.COMPLETED))
                .stream()
                .map(InstallmentResponse::new)
                .toList();
    }

    // 본인의 계좌인지, ACTIVE 상태의 존재하는 계좌인지 확인하는 메서드
    private Account checkAccount(long accountId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("계좌를 찾을 수 없습니다."));
        if (!account.getUser().getId().equals(user.getId())) throw new ForbiddenException("본인 계좌가 아닙니다.");
        if (account.getStatus() != AccountStatus.ACTIVE) throw new IllegalArgumentException("활성화되지 않은 계좌입니다.");
        return account;
    }

    // 해당 할부가 사용자의 할부인지 확인하는 메서드
    private Installment checkInstallment(long installmentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        Installment installment = installmentRepository.findById(installmentId)
                .orElseThrow(() -> new NotFoundException("할부를 찾을 수 없습니다."));
        if (!installment.getAccount().getUser().getId().equals(user.getId())) throw new ForbiddenException("본인의 할부가 아닙니다.");
        if (installment.getStatus() == InstallmentStatus.DELETED) throw new IllegalArgumentException("삭제된 할부입니다.");
        return installment;
    }
}
