package likelion.project.lionbank.service;

import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.AccountTransactionRepository;
import likelion.project.lionbank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.UUID;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@ActiveProfiles("test")
class AccountTransactionIntegrationTest {
    @Autowired AccountTransactionService service;
    @Autowired AccountRepository accounts;
    @Autowired UserRepository users;
    @MockitoSpyBean AccountTransactionRepository transactions;
    Long ownerId;
    Long accountId;

    @BeforeEach
    void setup() {
        String key = UUID.randomUUID().toString();
        User owner = users.save(User.create(key, key + "@example.com", "hash", "owner"));
        ownerId = owner.getId();
        accountId = accounts.saveAndFlush(Account.builder().user(owner)
                .accountNumber(key.replace("-", "").substring(0, 13))
                .accountName("test").bankName("bank").balance(100L).build()).getId();
    }

    @Test
    void commitsBalanceAndHistoryTogether() {
        service.deposit(ownerId, accountId, 50L, "deposit");
        service.withdraw(ownerId, accountId, 30L, "withdraw");
        assertThat(accounts.findById(accountId).orElseThrow().getBalance()).isEqualTo(120L);
        var history = transactions.findAll().stream()
                .filter(tx -> (tx.getReceiverAccount() != null && accountId.equals(tx.getReceiverAccount().getId()))
                        || (tx.getSenderAccount() != null && accountId.equals(tx.getSenderAccount().getId())))
                .toList();
        assertThat(history).hasSize(2);
        assertThat(history).extracting(AccountTransaction::getBalanceAfter).containsExactlyInAnyOrder(150L, 120L);
        assertThat(history).allSatisfy(tx -> assertThat(tx.getCreatedAt()).isNotNull());
    }

    @Test
    void historySaveFailureRollsBackBalance() {
        doThrow(new DataIntegrityViolationException("save failed")).when(transactions).save(any(AccountTransaction.class));
        assertThatThrownBy(() -> service.deposit(ownerId, accountId, 50L, null))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(accounts.findById(accountId).orElseThrow().getBalance()).isEqualTo(100L);
    }

    @Test
    void concurrentWithdrawalsCannotOverdraw() throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch start = new CountDownLatch(1);
            Callable<Boolean> withdraw = () -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) throw new AssertionError("start timeout");
                try {
                    service.withdraw(ownerId, accountId, 80L, null);
                    return true;
                } catch (IllegalArgumentException e) {
                    assertThat(e).hasMessage("잔액이 부족합니다.");
                    return false;
                }
            };
            Future<Boolean> first = executor.submit(withdraw);
            Future<Boolean> second = executor.submit(withdraw);
            try {
                assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            } finally {
                start.countDown();
            }
            assertThat(new Boolean[]{first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(true, false);
            assertThat(accounts.findById(accountId).orElseThrow().getBalance()).isEqualTo(20L);
        }
    }
}
