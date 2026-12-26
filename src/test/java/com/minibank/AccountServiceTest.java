package com.minibank;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void openAccountShouldFailWhenClientDoesNotExist() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> accountService.openAccount(1L, "123456")
        );

        verify(clientRepository).findById(1L);
        verifyNoInteractions(accountRepository, transactionRepository);
    }

    @Test
    void openAccountShouldCreateAccountWhenClientExists() {
        Client client = new Client(1L, "Иван", "ivan@mail.com");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account account = accountService.openAccount(1L, "123456");

        assertEquals(client, account.getClient());
        assertEquals("123456", account.getAccountNumber());
        assertEquals(java.math.BigDecimal.ZERO, account.getBalance());

        verify(clientRepository).findById(1L);
        verify(accountRepository).save(any(Account.class));
        verifyNoInteractions(transactionRepository);
    }
}

