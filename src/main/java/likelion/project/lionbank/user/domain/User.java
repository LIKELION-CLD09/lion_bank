package likelion.project.lionbank.user.domain;

import jakarta.persistence.*;
import likelion.project.lionbank.common.entity.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 서비스 회원(users 테이블).
 *
 * <p>외부에서 필드를 임의로 바꾸지 못하도록 setter를 두지 않는다.
 * 상태 변경은 {@link #withdraw()}처럼 의미가 드러나는 메서드로만 한다.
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
    // MySQL에서는 ENUM('ACTIVE','DELETED') 타입 컬럼으로 생성된다. (팀 DB 설계 기준)
    // 주의: UserStatus에 값을 추가하면 ddl-auto: update로는 컬럼 정의가 바뀌지 않으므로
    //       ALTER TABLE로 ENUM 목록을 직접 갱신해야 한다.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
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

    /*
     * 아래 change 메서드들은 JPA 변경 감지(dirty checking)로 트랜잭션이 끝날 때 UPDATE 쿼리가 자동 실행된다.
     * 그래서 서비스에서 save()를 다시 호출하지 않아도 된다.
     */

    public void changeName(String name) {
        this.name = name;
    }

    /** @param email 소문자로 정리하고 중복 검사를 마친 이메일 */
    public void changeEmail(String email) {
        this.email = email;
    }

    /** @param encodedPassword {@code PasswordEncoder}로 암호화한 새 비밀번호. 평문을 넘기면 안 된다. */
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
    }

    /**
     * 회원을 탈퇴 상태로 바꾼다. 탈퇴한 회원은 로그인할 수 없다.
     *
     * <p>잔액·구독·할부가 남아 있는지 같은 탈퇴 가능 조건은 호출하는 서비스에서 먼저 확인해야 한다.
     */
    public void withdraw() {
        this.status = UserStatus.DELETED;
    }

    /** 로그인 가능 여부 판단에 사용한다. */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

}
