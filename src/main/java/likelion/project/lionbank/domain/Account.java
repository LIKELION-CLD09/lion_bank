package likelion.project.lionbank.domain;


import jakarta.persistence.*;
import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.dto.AccountCreateRequest;
import likelion.project.lionbank.dto.AccountUpdateRequest;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 13, unique = true)
    private String accountNumber;

    @Column(nullable = false, length = 100)
    private String accountName;

    @Column(nullable = false)
    private Long balance;

    @Column(nullable = false, length = 100)
    private String bankName;

    @Enumerated(EnumType.STRING)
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
       if (this.balance == null) this.balance = 0L;
       this.status = AccountStatus.ACTIVE;
    }

    public void update(AccountUpdateRequest req){
        this.accountName = req.getAccountName();
    }

    public void deposit(Long amount){

        if(amount == null || amount <= 0)
            throw new IllegalArgumentException("금액은 0보다 커야합니다.");
        if (amount > Long.MAX_VALUE - this.balance)
            throw new IllegalArgumentException("입금 후 잔액이 허용 범위를 초과합니다.");
        this.balance += amount;

    }

    public void withdraw(Long amount){

        if(amount == null || amount <= 0)
            throw new IllegalArgumentException("금액은 0보다 커야합니다.");
        if(this.balance < amount)
            throw new IllegalArgumentException("잔액이 부족합니다.");
        this.balance -= amount;

    }

}
