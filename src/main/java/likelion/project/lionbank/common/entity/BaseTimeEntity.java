package likelion.project.lionbank.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 생성 일시(created_at)와 수정 일시(updated_at)를 공통으로 관리하는 상위 엔티티.
 *
 * <p>두 컬럼을 가진 엔티티는 이 클래스를 상속한다. 값은 JPA Auditing이 저장·수정 시점에
 * 자동으로 채우므로 서비스 코드에서 직접 설정하지 않는다.
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
