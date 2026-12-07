package com.minibank;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransferService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Сумма перевода должна быть положительной"
            );
        }

        Account from = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Счёт не найден: " + fromAccountId
                ));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Недостаточно средств на счёте " + fromAccountId
            );
        }

        from.setBalance(from.getBalance().subtract(amount));
        accountRepository.save(from);

        transactionRepository.save(new Transaction(
                from,
                amount.negate(),
                "TRANSFER_OUT",
                LocalDateTime.now()
        ));

        Account to = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Счёт не найден: " + toAccountId
                ));

        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(to);

        transactionRepository.save(new Transaction(
                to,
                amount,
                "TRANSFER_IN",
                LocalDateTime.now()
        ));
    }
}