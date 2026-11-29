package likelion.project.lionbank.user.domain;

import jakarta.persistence.*;
import likelion.project.lionbank.common.entity.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * 서비스 회원(users 테이블).
 *
 * <p>외부에서 필드를 임의로 바꾸지 못하도록 setter를 두지 않는다.
 * 상태 변경이 필요하면 의미가 드러나는 메서드(예: 탈퇴 처리)를 추가해서 바꾼다.
 */
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                // 제약 이름을 명시해 두면 DB 오류 로그에서 어떤 값이 중복됐는지 바로 알 수 있다.
                @UniqueConstraint(name = "uk_users_login_id", columnNames = "login_id"),
                @UniqueConstraint(name = "uk_users_email", columnNames = "email")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 전용. 외부에서는 create()로만 생성한다.
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "login_id", nullable = false, length = 50)
    private String loginId;

    @Column(nullable = false, length = 255)
    private String email;

    /** BCrypt 해시값. 평문 비밀번호는 어디에도 저장하지 않는다. */
    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, length = 50)
    private String name;

    // ORDINAL(순번)로 저장하면 enum 순서가 바뀔 때 기존 데이터의 의미가 달라지므로 문자열로 저장한다.
    // MySQL에서는 기본적으로 ENUM 타입 컬럼이 생성되는데, 그러면 상태값을 추가할 때마다
    // 테이블 정의를 바꿔야 하므로 VARCHAR로 지정한다.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    private User(String loginId, String email, String encodedPassword, String name) {
        this.loginId = loginId;
        this.email = email;
        this.password = encodedPassword;
        this.name = name;
        this.status = UserStatus.ACTIVE;
    }

    /**
     * 신규 회원을 ACTIVE 상태로 생성한다.
     *
     * @param encodedPassword {@code PasswordEncoder}로 암호화한 비밀번호. 평문을 넘기면 안 된다.
     */
    public static User create(String loginId, String email, String encodedPassword, String name) {
        return new User(loginId, email, encodedPassword, name);
    }
}
