package likelion.project.lionbank.service;

import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.common.TransactionType;
import likelion.project.lionbank.common.exception.NotFoundException;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.AccountTransaction;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.AccountTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountTransactionServiceTest {
    @Mock AccountRepository accounts;
    @Mock AccountTransactionRepository transactions;
    @InjectMocks AccountTransactionService service;
    Account account;

    @BeforeEach
    void setup() {
        User user = User.create("owner", "owner@example.com", "hash", "owner");
        ReflectionTestUtils.setField(user, "id", 1L);
        account = Account.builder().id(2L).user(user).balance(100L).status(AccountStatus.ACTIVE).build();
    }

    void found() { when(accounts.findByIdForUpdate(2L)).thenReturn(Optional.of(account)); }

    @Test
    void depositRecordsReceiverAndResultingBalance() {
        found();
        service.deposit(1L, 2L, 50L, "memo");
        ArgumentCaptor<AccountTransaction> captor = ArgumentCaptor.forClass(AccountTransaction.class);
        verify(transactions).save(captor.capture());
        AccountTransaction tx = captor.getValue();
        assertThat(account.getBalance()).isEqualTo(150L);
        assertThat(tx.getReceiverAccount()).isSameAs(account);
        assertThat(tx.getSenderAccount()).isNull();
        assertThat(tx.getTransactionType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(tx.getAmount()).isEqualTo(50L);
        assertThat(tx.getBalanceAfter()).isEqualTo(150L);
        assertThat(tx.getMemo()).isEqualTo("memo");
        assertThat(tx.getTransferId()).isNull();
    }

    @Test
    void withdrawEntireBalanceRecordsSender() {
        found();
        service.withdraw(1L, 2L, 100L, null);
        ArgumentCaptor<AccountTransaction> captor = ArgumentCaptor.forClass(AccountTransaction.class);
        verify(transactions).save(captor.capture());
        assertThat(account.getBalance()).isZero();
        assertThat(captor.getValue().getSenderAccount()).isSameAs(account);
        assertThat(captor.getValue().getReceiverAccount()).isNull();
        assertThat(captor.getValue().getTransactionType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(captor.getValue().getAmount()).isEqualTo(100L);
        assertThat(captor.getValue().getBalanceAfter()).isZero();
    }

    @ParameterizedTest @NullSource @ValueSource(longs = {0, -1})
    void invalidAmountsDoNotAccessDatabase(Long amount) {
        assertThatThrownBy(() -> service.deposit(1L, 2L, amount, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.withdraw(1L, 2L, amount, null)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(accounts, transactions);
    }

    @ParameterizedTest @EnumSource(value = AccountStatus.class, names = {"FREEZED", "DELETED"})
    void inactiveAccountsCannotTransact(AccountStatus status) {
        found(); account.setStatus(status);
        assertThatThrownBy(() -> service.deposit(1L, 2L, 1L, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.withdraw(1L, 2L, 1L, null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(account.getBalance()).isEqualTo(100L);
        verifyNoInteractions(transactions);
    }

    @Test
    void otherOwnerCannotTransact() {
        found();
        assertThatThrownBy(() -> service.deposit(3L, 2L, 1L, null)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.withdraw(3L, 2L, 1L, null)).isInstanceOf(AccessDeniedException.class);
        assertThat(account.getBalance()).isEqualTo(100L);
        verifyNoInteractions(transactions);
    }

    @Test
    void insufficientFundsAndOverflowLeaveBalanceUnchanged() {
        found();
        assertThatThrownBy(() -> service.withdraw(1L, 2L, 101L, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.deposit(1L, 2L, Long.MAX_VALUE, null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(account.getBalance()).isEqualTo(100L);
        verifyNoInteractions(transactions);
    }

    @Test
    void missingAccount() {
        when(accounts.findByIdForUpdate(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deposit(1L, 2L, 1L, null)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(transactions);
    }

    @Test
    void invalidMemoOrIdentityDoesNotAccessDatabase() {
        assertThatThrownBy(() -> service.deposit(1L, 2L, 1L, "a".repeat(256))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.withdraw(null, 2L, 1L, null)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.deposit(1L, null, 1L, null)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(accounts, transactions);
    }
}
