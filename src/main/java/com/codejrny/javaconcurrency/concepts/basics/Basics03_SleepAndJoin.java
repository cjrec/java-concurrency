package com.codejrny.javaconcurrency.concepts.basics;

/** {@code sleep} pauses the current thread. {@code join} waits for another thread to end. */
public class Basics03_SleepAndJoin {

    // Not volatile on purpose: join() alone makes the worker's write visible to main.
    private static int result;

    static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(500);             // pretend to do slow work
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            result = 42;
        }, "worker");

        long start = System.nanoTime();
        worker.start();

        worker.join(100);                      // wait at most 100 ms
        System.out.println("After join(100): finished? " + !worker.isAlive());

        worker.join();                         // wait as long as it takes
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println("After join():    finished? " + !worker.isAlive());
        System.out.println("Result: " + result + " (after about " + millis + " ms)");
    }
}
