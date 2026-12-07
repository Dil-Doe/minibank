package com.minibank;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;

public class BankService {

    public Client registerClient(String name, String email) {
        EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Client client = new Client(name, email);
            em.persist(client);

            tx.commit();
            return client;

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new IllegalStateException("Не удалось зарегистрировать клиента", e);
        } finally {
            em.close();
        }
    }

    public Account openAccount(Long clientId, String accountNumber) {
        EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Client client = em.find(Client.class, clientId);

            if (client == null) {
                throw new IllegalArgumentException("Клиент не найден: " + clientId);
            }

            Account account = new Account(client, accountNumber, BigDecimal.ZERO);
            em.persist(account);

            tx.commit();
            return account;

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Account getAccount(Long accountId) {
        EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();

        try {
            Account account = em.find(Account.class, accountId);

            if (account == null) {
                throw new IllegalArgumentException("Счёт не найден: " + accountId);
            }

            return account;
        } finally {
            em.close();
        }
    }

    public Client getClient(Long clientId) {
        EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();

        try {
            Client client = em.find(Client.class, clientId);

            if (client == null) {
                throw new IllegalArgumentException("Клиент не найден: " + clientId);
            }

            return client;
        } finally {
            em.close();
        }
    }

    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {

        EntityManager em1 = HibernateUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx1 = em1.getTransaction();

        try {
            tx1.begin();

            Account from = em1.find(Account.class, fromAccountId);

            if (from == null) {
                throw new IllegalArgumentException(
                        "Счёт не найден: " + fromAccountId
                );
            }

            if (from.getBalance().compareTo(amount) < 0) {
                throw new IllegalStateException(
                        "Недостаточно средств на счёте " + fromAccountId
                );
            }

            from.setBalance(from.getBalance().subtract(amount));

            em1.persist(new Transaction(
                    from,
                    amount.negate(),
                    "TRANSFER_OUT",
                    java.time.LocalDateTime.now()
            ));

            tx1.commit();

        } catch (RuntimeException e) {
            if (tx1.isActive()) {
                tx1.rollback();
            }
            throw e;
        } finally {
            em1.close();
        }

        EntityManager em2 = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();
        EntityTransaction tx2 = em2.getTransaction();

        try {
            tx2.begin();

            Account to = em2.find(Account.class, toAccountId);

            if (to == null) {
                throw new IllegalArgumentException(
                        "Счёт не найден: " + toAccountId
                );
            }

            to.setBalance(to.getBalance().add(amount));

            em2.persist(new Transaction(
                    to,
                    amount,
                    "TRANSFER_IN",
                    java.time.LocalDateTime.now()
            ));

            tx2.commit();

        } catch (RuntimeException e) {
            if (tx2.isActive()) {
                tx2.rollback();
            }
            throw e;
        } finally {
            em2.close();
        }
    }

    public void deposit(Long accountId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Сумма пополнения должна быть положительной"
            );
        }

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Account account = em.find(Account.class, accountId);

            if (account == null) {
                throw new IllegalArgumentException(
                        "Счёт не найден: " + accountId
                );
            }

            account.setBalance(account.getBalance().add(amount));

            em.persist(new Transaction(
                    account,
                    amount,
                    "DEPOSIT",
                    java.time.LocalDateTime.now()
            ));

            tx.commit();

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Client> getAllClients() {
        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {
            return em.createQuery(
                    "SELECT DISTINCT c FROM Client c LEFT JOIN FETCH c.accounts",
                    Client.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public void removeAccountFromClient(Long clientId, Long accountId) {
        EntityManager em = HibernateUtil.getEntityManagerFactory().createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Client client = em.find(Client.class, clientId);
            Account account = em.find(Account.class, accountId);

            if (client == null || account == null) {
                throw new IllegalArgumentException("Клиент или аккаунт не найден");
            }

            client.removeAccount(account);

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}