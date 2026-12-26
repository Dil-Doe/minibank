package com.minibank;

import org.springframework.web.bind.annotation.*;

@RestController
public class BankController {

    private final ClientService clientService;
    private final AccountService accountService;
    private final TransferService transferService;

    public BankController(
            ClientService clientService,
            AccountService accountService,
            TransferService transferService
    ) {
        this.clientService = clientService;
        this.accountService = accountService;
        this.transferService = transferService;
    }

    @PostMapping("/clients")
    public String registerClient(@RequestBody ClientRequest request) {
        if (request.name() == null || request.name().isBlank()
                || request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("Необходимо указать имя и email");
        }

        Client client = clientService.registerClient(
                request.name(),
                request.email()
        );

        return "Клиент успешно создан. ID: " + client.getId();
    }

    public record ClientRequest(String name, String email) {
    }

    @PostMapping("/accounts")
    public String openAccount(@RequestBody AccountRequest request) {
        if (request.clientId() == null
                || request.accountNumber() == null
                || request.accountNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Необходимо указать clientId и accountNumber"
            );
        }

        Account account = accountService.openAccount(
                request.clientId(),
                request.accountNumber()
        );

        return "Счёт успешно создан. ID: " + account.getId();
    }

    public record AccountRequest(Long clientId, String accountNumber) {
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferRequest request) {
        if (request.fromAccountId() == null
                || request.toAccountId() == null
                || request.amount() == null
                || request.amount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Некорректные данные запроса"
            );
        }

        transferService.transfer(
                request.fromAccountId(),
                request.toAccountId(),
                request.amount()
        );

        return "Перевод успешно выполнен";
    }

    public record TransferRequest(
            Long fromAccountId,
            Long toAccountId,
            java.math.BigDecimal amount
    ) {
    }

    @GetMapping("/transfer")
    public String transferGet(
            @RequestParam Long fromAccountId,
            @RequestParam Long toAccountId,
            @RequestParam java.math.BigDecimal amount
    ) {
        transferService.transfer(fromAccountId, toAccountId, amount);
        return "Перевод успешно выполнен";
    }

    @PostMapping("/accounts/deposit")
    public String deposit(@RequestBody DepositRequest request) {
        accountService.deposit(request.accountId(), request.amount());
        return "Счёт успешно пополнен";
    }

    public record DepositRequest(
            Long accountId,
            java.math.BigDecimal amount
    ) {
    }
}