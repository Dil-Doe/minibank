package com.minibank;

import org.springframework.stereotype.Service;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;

    public ClientService(
            ClientRepository clientRepository,
            AccountRepository accountRepository
    ) {
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
    }

    public Client registerClient(String name, String email) {
        Client client = new Client(name, email);
        return clientRepository.save(client);
    }

    public Client getClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Клиент не найден: " + clientId
                ));
    }

    public java.util.List<Client> getAllClients() {
        return clientRepository.findAllWithAccounts();
    }

    public java.util.List<Account> getClientAccounts(Long clientId) {
        getClient(clientId);
        return accountRepository.findByClient_Id(clientId);
    }
}