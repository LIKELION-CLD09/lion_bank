package likelion.project.lionbank.repository;

import likelion.project.lionbank.common.SubscriptionStatus;
import likelion.project.lionbank.domain.Subscription;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    @EntityGraph(attributePaths = "account")
    List<Subscription> findByAccountUserLoginIdAndStatus(String username, SubscriptionStatus status);

    boolean existsByAccountIdAndStatus(Long accountId, SubscriptionStatus status);

    /**
     * 회원의 계좌에 걸린 구독 중 해당 상태인 구독을 모두 조회한다. (회원 탈퇴 시 구독 해지용)
     *
     * <p>메서드 이름의 AccountUserId는 Subscription.account.user.id 경로로 해석된다.
     * 위의 loginId 버전과 달리, 서비스가 세션에서 꺼낸 회원 ID를 그대로 쓸 수 있다.
     */
    List<Subscription> findByAccountUserIdAndStatus(Long userId, SubscriptionStatus status);
}
