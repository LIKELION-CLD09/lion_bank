package likelion.project.lionbank.domain;


import jakarta.persistence.*;
import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.dto.AccountRequest;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name="accounts")
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
public class Account {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 병합 전 User 클래스로 수정 예정
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Long user;

    @Column(nullable = false, length = 13, unique = true)
    private String accountNumber;

    @Column(nullable = false, length = 100)
    private String accountName;

    @Column(nullable = false)
    private Long balance;

    @Column(nullable = false, length = 100)
    private String bankName;

    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    private void onCreate(){
       this.balance = 0L;
       this.status = AccountStatus.ACTIVE;
    }

    public void update(AccountRequest req){
        this.accountName = req.getAccountName();
        this.bankName = req.getBankName();
        this.accountNumber = req.getAccountNumber();
        this.balance = req.getBalance();
    }

    public void deposit(Long amount){

        if(amount == null || amount < 0)
            throw new IllegalArgumentException("금액은 0보다 커야합니다.");
        this.balance += amount;

    }

    public void withdraw(Long amount){

        if(amount == null || amount < 0)
            throw new IllegalArgumentException("금액은 0보다 커야합니다.");
        if(this.balance < amount)
            throw new IllegalStateException("잔액이 부족합니다.");
        this.balance -= amount;

    }

}
