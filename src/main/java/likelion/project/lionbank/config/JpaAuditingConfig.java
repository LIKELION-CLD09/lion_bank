package likelion.project.lionbank.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing(생성·수정 일시 자동 기록) 활성화 설정.
 *
 * <p>메인 애플리케이션 클래스에 {@code @EnableJpaAuditing}을 붙이지 않고 분리한 이유는,
 * {@code @WebMvcTest}처럼 JPA를 띄우지 않는 슬라이스 테스트에서 Auditing 설정 때문에
 * 컨텍스트 로딩이 실패하는 것을 막기 위해서다.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
