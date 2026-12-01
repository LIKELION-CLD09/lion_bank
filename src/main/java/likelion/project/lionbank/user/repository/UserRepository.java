package likelion.project.lionbank.user.repository;

import likelion.project.lionbank.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 회원 조회·저장 리포지토리.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** 탈퇴 회원도 포함해 검사한다. 탈퇴한 회원의 아이디는 재사용할 수 없다. */
    boolean existsByLoginId(String loginId);

    /** 탈퇴 회원도 포함해 검사한다. 탈퇴한 회원의 이메일은 재사용할 수 없다. */
    boolean existsByEmail(String email);

    /** 로그인 시 아이디로 회원을 찾는다. 탈퇴 여부는 조회 후 상태로 판단한다. */
    Optional<User> findByLoginId(String loginId);
}
