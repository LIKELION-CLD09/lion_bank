package likelion.project.lionbank.repository;

import likelion.project.lionbank.common.InstallmentStatus;
import likelion.project.lionbank.domain.Installment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {
    @EntityGraph(attributePaths = "account")
    List<Installment> findByAccountUserLoginIdAndStatusIn(String username, List<InstallmentStatus> statuses);

    boolean existsByAccountIdAndStatus(Long accountId, InstallmentStatus status);

    /**
     * 회원의 계좌에 걸린 할부 중 해당 상태인 것이 하나라도 있는지 확인한다. (회원 탈퇴 조건 검사용)
     *
     * <p>메서드 이름의 AccountUserId는 Installment.account.user.id 경로로 해석된다.
     * exists 쿼리는 목록을 다 읽지 않고 한 건만 찾으면 멈추므로 count보다 가볍다.
     */
    boolean existsByAccountUserIdAndStatus(Long userId, InstallmentStatus status);
}
