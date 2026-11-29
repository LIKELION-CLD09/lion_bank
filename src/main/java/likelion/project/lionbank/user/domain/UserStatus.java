package likelion.project.lionbank.user.domain;

/**
 * 회원 상태.
 */
public enum UserStatus {

    /** 정상 이용 중. */
    ACTIVE,

    /**
     * 탈퇴한 회원.
     *
     * <p>계좌·거래 내역이 회원을 참조하므로 행을 지우지 않고 상태만 바꾼다(소프트 삭제).
     * 이 상태의 회원은 로그인할 수 없다.
     */
    DELETED
}
