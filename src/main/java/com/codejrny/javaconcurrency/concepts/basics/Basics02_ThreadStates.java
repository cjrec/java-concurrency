package com.codejrny.javaconcurrency.concepts.basics;

/**
 * Puts threads into each of the six {@link Thread.State} values and prints them.
 */
public class Basics02_ThreadStates {

    private static final Object LOCK = new Object();    // any object can be a lock
    private static volatile boolean spin = true;        // volatile: the thread spinner sees the change

    static void main(String[] args) throws InterruptedException {
        // The loop keeps this thread busy, so that we can see it in the state RUNNABLE.
        Thread spinner = new Thread(() -> {
            while (spin) {                     // runs until main sets spin to false
                // Tells the processor: "this loop is only waiting", so it can save energy.
                // The thread does not sleep here. The loop also works without this line.
                Thread.onSpinWait();
            }
        });
        System.out.println("Before start():        " + spinner.getState());

        spinner.start();
        show("Executing code:        ", spinner, Thread.State.RUNNABLE);
        spin = false;                          // ends the loop, so run() returns
        spinner.join();
        System.out.println("After run() returned:  " + spinner.getState());

        Thread sleeper = new Thread(() -> pause(60_000));    // 60,000 ms = 1 minute
        sleeper.start();
        show("Inside sleep(60s):     ", sleeper, Thread.State.TIMED_WAITING);

        Thread joiner = new Thread(() -> {
            try {
                sleeper.join();                // no timeout: waits until sleeper ends
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();    // keep the interrupt request
            }
        });
        joiner.start();
        show("Inside join():         ", joiner, Thread.State.WAITING);

        Thread blocked = new Thread(() -> {
            synchronized (LOCK) {
                System.out.println("blocked got the lock");
            }
        });
        synchronized (LOCK) {                  // main holds the lock...
            blocked.start();                   // ...so this thread cannot enter
            show("Waiting for a lock:    ", blocked, Thread.State.BLOCKED);
        }                                      // main releases the lock: blocked gets it, and finishes

        // sleeper would sleep for a minute. interrupt() ends the sleep, so sleeper finishes.
        // joiner only waits for sleeper, so joiner finishes too.
        sleeper.interrupt();
        // Wait for all three threads. After that, main returns, and the program ends.
        sleeper.join();
        joiner.join();
        blocked.join();                        // returns, because main does not hold the lock any more
    }

    /**
     * Waits (up to 2s) for the expected state, then prints whatever the state really is.
     */
    private static void show(String label, Thread t, Thread.State expected) {
        long deadline = System.nanoTime() + 2_000_000_000L;    // now + 2 seconds, in nanoseconds
        while (t.getState() != expected && System.nanoTime() < deadline) {
            Thread.onSpinWait();               // only waiting, as in spinner
        }
        System.out.println(label + t.getState());
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();        // keep the interrupt request
        }
    }
}
