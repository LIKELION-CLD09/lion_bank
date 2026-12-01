package likelion.project.lionbank.security;

import likelion.project.lionbank.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인 시 Spring Security가 호출해 회원 정보를 조회한다.
 *
 * <p>비밀번호 비교와 탈퇴 회원 차단(isEnabled)은 Spring Security가 처리한다.
 * 여기서는 아이디로 회원을 찾아 {@link CustomUserDetails}로 바꿔 주기만 한다.
 * 이 빈이 등록되면 Spring Boot가 만들던 임시 계정("Using generated security password")은 더 이상 생성되지 않는다.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * @throws UsernameNotFoundException 해당 아이디의 회원이 없는 경우.
     *         Spring Security가 이 예외를 비밀번호 오류와 같은 예외로 바꿔 주므로,
     *         응답에서는 아이디 존재 여부가 드러나지 않는다.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        return userRepository.findByLoginId(loginId)
                .map(CustomUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("존재하지 않는 회원: " + loginId));
    }
}
