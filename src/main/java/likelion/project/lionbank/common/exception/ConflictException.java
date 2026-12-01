package likelion.project.lionbank.common.exception;

/**
 * 요청 형식은 올바르지만, 현재 데이터 상태 때문에 처리할 수 없을 때 던진다. (HTTP 409 Conflict)
 *
 * <p>예) 잔액이 남은 계좌나 납부 중인 할부가 있는데 회원 탈퇴를 요청한 경우
 *
 * <p>DuplicateException(값 중복)과 HTTP 상태는 같지만 응답 code를 "CONFLICT"로 따로 주어,
 * 프론트엔드가 "중복"과 "지금 상태로는 불가"를 구분해 안내할 수 있게 한다.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}