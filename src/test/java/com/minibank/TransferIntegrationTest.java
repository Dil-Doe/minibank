package com.minibank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransferIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository;

    private Account from;
    private Account to;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        clientRepository.deleteAll();

        Client client = clientRepository.save(
                new Client("Иван", "ivan" + System.nanoTime() + "@mail.com")
        );

        from = accountRepository.save(
                new Account(client, "FROM" + System.nanoTime(),
                        new BigDecimal("15000"))
        );

        to = accountRepository.save(
                new Account(client, "TO" + System.nanoTime(),
                        new BigDecimal("5000"))
        );
    }

    @Test
    void transferShouldChangeBalancesInDatabase() throws Exception {
        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fromAccountId": %d,
                                    "toAccountId": %d,
                                    "amount": 3000
                                }
                                """.formatted(from.getId(), to.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string("Перевод успешно выполнен"));

        assertBalance(from.getId(), "12000");
        assertBalance(to.getId(), "8000");
    }

    @Test
    void transferShouldFailWhenFundsAreInsufficient() throws Exception {
        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fromAccountId": %d,
                                    "toAccountId": %d,
                                    "amount": 20000
                                }
                                """.formatted(from.getId(), to.getId())))
                .andExpect(status().isConflict());

        assertBalance(from.getId(), "15000");
        assertBalance(to.getId(), "5000");
    }

    @Test
    void transferShouldRollbackWhenDestinationAccountDoesNotExist() throws Exception {
        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fromAccountId": %d,
                                    "toAccountId": 999999
                                    ,"amount": 3000
                                }
                                """.formatted(from.getId())))
                .andExpect(status().isNotFound());

        assertBalance(from.getId(), "15000");
    }

    private void assertBalance(Long accountId, String expected) {
        BigDecimal actual = accountRepository.findById(accountId)
                .orElseThrow()
                .getBalance();

        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
