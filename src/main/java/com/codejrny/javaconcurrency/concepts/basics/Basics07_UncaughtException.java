package com.codejrny.javaconcurrency.concepts.basics;

/** An exception ends only the thread that threw it. The caller's try/catch never sees it. */
public class Basics07_UncaughtException {

    static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            throw new IllegalStateException("boom");
        }, "worker");

        // Without a handler, the JVM just prints the stack trace to System.err.
        worker.setUncaughtExceptionHandler((t, e) ->
                System.out.println("handler: " + t.getName() + " died with: " + e.getMessage()));

        try {
            worker.start();
            worker.join();
        } catch (IllegalStateException e) {
            System.out.println("main caught it");          // never printed
        }
        System.out.println("main: still running");
    }
}
