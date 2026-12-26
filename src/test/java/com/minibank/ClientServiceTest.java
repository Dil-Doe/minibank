package com.minibank;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private ClientService clientService;

    @Test
    void registerClientShouldSaveClient() {
        Client client = new Client("Иван", "ivan@mail.com");

        when(clientRepository.save(any(Client.class))).thenReturn(client);

        Client result = clientService.registerClient("Иван", "ivan@mail.com");

        assertEquals("Иван", result.getName());
        assertEquals("ivan@mail.com", result.getEmail());

        verify(clientRepository).save(any(Client.class));
        verifyNoMoreInteractions(clientRepository);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void getClientShouldReturnClient() {
        Client client = new Client(1L, "Иван", "ivan@mail.com");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        Client result = clientService.getClient(1L);

        assertEquals(client, result);

        verify(clientRepository).findById(1L);
        verifyNoMoreInteractions(clientRepository);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void getClientShouldFailWhenClientDoesNotExist() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> clientService.getClient(1L)
        );

        verify(clientRepository).findById(1L);
        verifyNoMoreInteractions(clientRepository);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void getClientAccountsShouldUseRepositoriesOnly() {
        Client client = new Client(1L, "Иван", "ivan@mail.com");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountRepository.findByClient_Id(1L)).thenReturn(java.util.List.of());

        clientService.getClientAccounts(1L);

        verify(clientRepository).findById(1L);
        verifyNoMoreInteractions(clientRepository);

        verify(accountRepository).findByClient_Id(1L);
        verifyNoMoreInteractions(accountRepository);
    }
}
