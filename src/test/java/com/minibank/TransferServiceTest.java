package com.minibank;

import com.minibank.kafka.TransactionEventProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransactionEventProducer eventProducer;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransferService transferService;

    private MinibankProperties properties;
    private Account from;
    private Account to;

    @BeforeEach
    void setUp() {
        properties = new MinibankProperties();
        transferService = new TransferService(
                accountRepository,
                transactionRepository,
                properties,
                eventProducer
        );

        Client client = new Client(1L, "Иван", "ivan@mail.com");
        from = new Account(client, "111", new BigDecimal("15000"));
        to = new Account(client, "222", new BigDecimal("5000"));
    }

    @Test
    void transferShouldMoveMoneySuccessfully() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));

        transferService.transfer(1L, 2L, new BigDecimal("3000"));

        assertEquals(new BigDecimal("12000"), from.getBalance());
        assertEquals(new BigDecimal("8000"), to.getBalance());

        verify(accountRepository).save(from);
        verify(accountRepository).save(to);
        verify(transactionRepository, times(2)).save(any(Transaction.class));
    }

    @Test
    void transferShouldFailWhenInsufficientFunds() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));

        assertThrows(
                IllegalStateException.class,
                () -> transferService.transfer(1L, 2L, new BigDecimal("20000"))
        );

        assertEquals(new BigDecimal("15000"), from.getBalance());

        verify(accountRepository).findById(1L);
        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void transferShouldFailWhenSourceAccountDoesNotExist() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, new BigDecimal("1000"))
        );

        verify(accountRepository).findById(1L);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transferShouldFailWhenDestinationAccountDoesNotExist() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(1L, 2L, new BigDecimal("1000"))
        );

        verify(accountRepository, times(2)).findById(anyLong());
    }

    @Test
    void transferShouldWorkForLargeAmount() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));

        transferService.transfer(1L, 2L, new BigDecimal("10000"));

        assertEquals(new BigDecimal("5000"), from.getBalance());
        assertEquals(new BigDecimal("15000"), to.getBalance());

        verify(accountRepository, times(2)).save(any(Account.class));
        verify(transactionRepository, times(2)).save(any(Transaction.class));
    }
}
