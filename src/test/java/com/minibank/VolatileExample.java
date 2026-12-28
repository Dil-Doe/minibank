package com.minibank;

public class VolatileExample {

    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {

        Thread worker = new Thread(() -> {
            System.out.println("Рабочий поток запущен");

            while (running) {
            }

            System.out.println("Рабочий поток завершён");
        });

        worker.start();

        Thread.sleep(1000);

        System.out.println("Главный поток останавливает рабочий поток");
        running = false;

        worker.join(3000);

        if (worker.isAlive()) {
            System.out.println("Рабочий поток не увидел изменение running и завис");
        } else {
            System.out.println("Рабочий поток завершился");
        }

        System.exit(0);
    }
}

