package likelion.project.lionbank.domain;

import jakarta.persistence.*;
import likelion.project.lionbank.common.InstallmentStatus;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import likelion.project.lionbank.domain.Account;
import java.time.LocalDateTime;

@Entity
@Table(name="installments")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Installment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private long totalAmount;

    @Column(nullable = false)
    private int installmentMonths;

    @Column(nullable = false)
    private int billingAnchorDate;

    @Column(nullable = false)
    private int paidInstallments;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InstallmentStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        this.status = InstallmentStatus.ACTIVE;
    }
}