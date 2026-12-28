package com.minibank;

import java.util.concurrent.CompletableFuture;

public class CompletableFutureExample {

    public static void main(String[] args) {

        long sequentialStart = System.currentTimeMillis();

        checkClient();
        checkFraud();
        checkBalance();

        long sequentialTime = System.currentTimeMillis() - sequentialStart;

        System.out.println("Последовательное выполнение: " + sequentialTime + " мс");

        long parallelStart = System.currentTimeMillis();

        CompletableFuture<Boolean> clientCheck =
                CompletableFuture.supplyAsync(() -> checkClient());

        CompletableFuture<Boolean> fraudCheck =
                CompletableFuture.supplyAsync(() -> checkFraud());

        CompletableFuture<Boolean> balanceCheck =
                CompletableFuture.supplyAsync(() -> checkBalance());

        CompletableFuture.allOf(
                clientCheck,
                fraudCheck,
                balanceCheck
        ).join();

        boolean result = clientCheck.join()
                && fraudCheck.join()
                && balanceCheck.join();

        long parallelTime = System.currentTimeMillis() - parallelStart;

        System.out.println("Можно выполнить перевод: " + result);
        System.out.println("Параллельное выполнение: " + parallelTime + " мс");
    }

    private static boolean checkClient() {
        sleep(2000);
        return true;
    }

    private static boolean checkFraud() {
        sleep(2000);
        return true;
    }

    private static boolean checkBalance() {
        sleep(2000);
        return true;
    }

    private static void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}