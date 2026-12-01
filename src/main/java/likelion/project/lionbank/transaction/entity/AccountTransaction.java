
package likelion.project.lionbank.transaction.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account_transactions")
// DB의 account_transactions 테이블과 연결

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class AccountTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 거래내역 / 고유 번호

    @Column(name = "sender_account_id")
    private Long senderAccountID;
    // 출금 / 계좌 ID 입금 거래에서는 NULL

    @Column(name = "receiver_account_id")
    private Long receiverAccountID;
    // 입금 / 계좌 ID 출금 거래에서는 NULL

    @Column(name = "transfer_id", length = 36)
    private String transferId;
    // 송금 / 식별자 입출금 거래에서는 NULL

    @Column(name = "transaction_type", nullable = false, length = 30)
    private String transactionType;
    // 거래 유형 / 입금은 DEPOSIT, 출금은 WITHDRAWAL

    @Column(name = "amount", nullable = false, precision = 19, scale = 0)
    private BigDecimal amount;
    // 거래 금액 / 명세에 따라 항상 양수로 저장

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 0)
    private BigDecimal balanceAfter;
    // 거래 처리 직후 계좌 잔액 저장

    @Column(name = "memo", length = 255)
    private String memo;
    // 거래 메모 / 입력하지 않으면 NULL

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    // 거래가 발생한 날짜와 시간을 저장

    public AccountTransaction(
            Long senderAccountID,
            Long receiverAccountID,
            String transferId,
            String transactionType,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String memo
    ) {
        this.senderAccountID = senderAccountID;
        this.receiverAccountID = receiverAccountID;
        this.transferId = transferId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.memo = memo;
    }
    // 입금 및 출금 거래내역 생성에 필요한 값을 전달받는 생성자

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    // DB에 처음 저장되기 직전에 거래 일시를 자동으로 설정
}
