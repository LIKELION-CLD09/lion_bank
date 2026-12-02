package likelion.project.lionbank.controller;

import jakarta.persistence.EntityManager;
import likelion.project.lionbank.common.AccountStatus;
import likelion.project.lionbank.domain.Account;
import likelion.project.lionbank.domain.User;
import likelion.project.lionbank.repository.AccountRepository;
import likelion.project.lionbank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AccountControllerTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired AccountRepository accounts;
    @Autowired EntityManager em;

    @Test
    void depositAndWithdrawJsonRequestsAppearInHistory() throws Exception {
        User owner = owner("cash-owner");
        Account account = account(owner);
        var principal = new likelion.project.lionbank.security.CustomUserDetails(owner);
        String path = "/api/accounts/" + account.getId();
        mvc.perform(post(path + "/deposit").with(user(principal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100,\"memo\":\"deposit-check\"}"))
                .andExpect(status().isOk());
        mvc.perform(post(path + "/withdraw").with(user(principal))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":100}"))
                .andExpect(status().isOk());
        assertEquals(0L, account.getBalance());
        mvc.perform(get("/api/account_transactions").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content[*].accountId", org.hamcrest.Matchers.everyItem(
                        org.hamcrest.Matchers.is(account.getId().intValue()))));
        mvc.perform(post(path + "/withdraw").with(user(principal))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":1}"))
                .andExpect(status().isBadRequest());
    }

    private User owner(String loginId) {
        return users.save(User.create(loginId, loginId + "@example.com", "hash", loginId));
    }

    private Account account(User owner) {
        return accounts.saveAndFlush(Account.builder().user(owner).accountNumber("1234567890123")
                .accountName("Savings").bankName("Bank").balance(0L).build());
    }

    @Test
    void createPreservesOwnerAndInitialBalance() throws Exception {
        Long ownerId = owner("owner").getId();
        mvc.perform(post("/api/accounts").with(user("owner"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountNumber":"1234567890123","accountName":"Savings","bankName":"Bank","balance":12345}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        em.flush();
        em.clear();
        Account saved = accounts.findAll().getFirst();
        assertEquals(ownerId, saved.getUser().getId());
        assertEquals(12345L, saved.getBalance());
        assertEquals(AccountStatus.ACTIVE, saved.getStatus());
        mvc.perform(get("/api/accounts").with(user("owner")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].balance").value(12345));
    }

    @Test
    void invalidBalancesReturn400() throws Exception {
        owner("owner");
        for (String balance : new String[]{"null", "-1"}) {
            mvc.perform(post("/api/accounts").with(user("owner"))
                            .contentType(MediaType.APPLICATION_JSON).content("""
                            {"accountNumber":"1234567890123","accountName":"Savings","bankName":"Bank","balance":%s}
                            """.formatted(balance)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
        }
        assertEquals(0, accounts.count());
    }

    @Test
    void ownerCanReadRenameAndDeleteZeroBalanceAccount() throws Exception {
        Account account = account(owner("owner"));
        String path = "/api/accounts/" + account.getId();
        mvc.perform(get(path).with(user("owner"))).andExpect(status().isOk());
        mvc.perform(post(path).with(user("owner")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountName\":\"Renamed\"}"))
                .andExpect(status().isOk());
        assertEquals("Renamed", account.getAccountName());
        mvc.perform(delete(path).with(user("owner"))).andExpect(status().isOk());
        assertEquals(AccountStatus.DELETED, account.getStatus());
    }

    @Test
    void otherUserCannotReadRenameOrDeleteAccount() throws Exception {
        Account account = account(owner("owner"));
        owner("other");
        String path = "/api/accounts/" + account.getId();
        mvc.perform(get(path).with(user("other"))).andExpect(status().isForbidden());
        mvc.perform(post(path).with(user("other")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountName\":\"Stolen\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete(path).with(user("other"))).andExpect(status().isForbidden());
        assertEquals("Savings", account.getAccountName());
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }

    @Test
    void listIncludesAllStatusesButOnlyOwnedAccounts() throws Exception {
        User owner = owner("list-owner");
        User other = owner("list-other");
        for (AccountStatus status : AccountStatus.values()) {
            Account account = accounts.saveAndFlush(Account.builder().user(owner)
                    .accountNumber("owned-" + status.ordinal()).accountName("Owned")
                    .bankName("Bank").balance(0L).build());
            account.setStatus(status);
        }
        accounts.saveAndFlush(Account.builder().user(other).accountNumber("other-account")
                .accountName("Other").bankName("Bank").balance(0L).build());
        em.flush();
        em.clear();

        mvc.perform(get("/api/accounts").with(user("list-owner")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[*].status", org.hamcrest.Matchers.containsInAnyOrder(
                        "ACTIVE", "FREEZED", "DELETED")))
                .andExpect(jsonPath("$.data[*].accountName", org.hamcrest.Matchers.everyItem(
                        org.hamcrest.Matchers.is("Owned"))));
    }
}
