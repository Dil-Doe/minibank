package com.minibank;

import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ClientRepository clientRepository;

    public AccountService(
            ClientRepository clientRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account openAccount(Long clientId, String accountNumber) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Клиент не найден: " + clientId
                ));

        Account account = new Account(
                client,
                accountNumber,
                java.math.BigDecimal.ZERO
        );

        return accountRepository.save(account);
    }

    public Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Счёт не найден: " + accountId
                ));
    }

    public java.util.List<Account> getAccountsByClientId(Long clientId) {
        return accountRepository.findByClient_Id(clientId);
    }

    public void deposit(Long accountId, java.math.BigDecimal amount) {
        if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Сумма пополнения должна быть положительной"
            );
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Счёт не найден: " + accountId
                ));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction(
                account,
                amount,
                "DEPOSIT",
                java.time.LocalDateTime.now()
        );

        transactionRepository.save(transaction);
    }
}