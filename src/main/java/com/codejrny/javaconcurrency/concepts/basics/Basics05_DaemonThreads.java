package com.codejrny.javaconcurrency.concepts.basics;

/** The JVM exits when only daemon threads are left. It does not wait for them. */
public class Basics05_DaemonThreads {

    static void main(String[] args) throws InterruptedException {
        Thread daemon = new Thread(() -> {
            try {
                while (true) {
                    System.out.println("daemon: still working");
                    Thread.sleep(200);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                System.out.println("daemon: cleanup");   // not printed: the JVM is already gone
            }
        });
        daemon.setDaemon(true);                // must be called before start()
        daemon.start();

        Thread.sleep(500);
        System.out.println("main: done. The JVM exits now and the daemon is cut off.");
        // Try setDaemon(false): the program then runs until you stop it.
    }
}
