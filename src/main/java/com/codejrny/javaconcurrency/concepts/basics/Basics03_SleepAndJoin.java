package com.codejrny.javaconcurrency.concepts.basics;

/**
 * {@code sleep} pauses the current thread. {@code join} waits for another thread to end.
 */
public class Basics03_SleepAndJoin {

    // worker writes it, and main reads it after join().
    // It does not need volatile: after join(), main sees everything that worker wrote.
    private static int result;

    static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(500);             // pauses worker for 500 ms, in place of slow work
            } catch (InterruptedException e) {
                // We only get here if another thread interrupts the sleep. Nobody does that here.
                Thread.currentThread().interrupt();    // keep the interrupt request
                return;                        // worker ends without a result
            }
            result = 42;                       // the last line of worker: after it, worker is finished
        }, "worker");

        long start = System.nanoTime();        // to measure the time, in nanoseconds
        worker.start();

        // main waits until worker is finished, but not longer than 100 ms.
        // worker needs 500 ms, so main continues first. worker is not stopped.
        worker.join(100);
        // isAlive() is true until the thread is finished. The ! turns it around.
        System.out.println("After join(100): finished? " + !worker.isAlive());

        // No time limit: main waits until worker is finished.
        worker.join();
        long millis = (System.nanoTime() - start) / 1_000_000;    // from nanoseconds to milliseconds
        System.out.println("After join():    finished? " + !worker.isAlive());
        System.out.println("Result: " + result + " (after about " + millis + " ms)");
    }   // main ends here. worker is already finished, so the program ends too.
}
