package com.codejrny.javaconcurrency.concepts.basics;

/** Puts threads into each of the six {@link Thread.State} values and prints them. */
public class Basics02_ThreadStates {

    private static final Object LOCK = new Object();
    private static volatile boolean spin = true;

    static void main(String[] args) throws InterruptedException {
        Thread spinner = new Thread(() -> { while (spin) { Thread.onSpinWait(); } });
        System.out.println("Before start():        " + spinner.getState());

        spinner.start();
        show("Executing code:        ", spinner, Thread.State.RUNNABLE);
        spin = false;
        spinner.join();
        System.out.println("After run() returned:  " + spinner.getState());

        Thread sleeper = new Thread(() -> pause(60_000));
        sleeper.start();
        show("Inside sleep(60s):     ", sleeper, Thread.State.TIMED_WAITING);

        Thread joiner = new Thread(() -> {
            try {
                sleeper.join();                // no timeout: waits until sleeper ends
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        joiner.start();
        show("Inside join():         ", joiner, Thread.State.WAITING);

        Thread blocked = new Thread(() -> { synchronized (LOCK) { /* got the lock */ } });
        synchronized (LOCK) {                  // main holds the lock...
            blocked.start();                   // ...so this thread cannot enter
            show("Waiting for a lock:    ", blocked, Thread.State.BLOCKED);
        }

        sleeper.interrupt();                   // wake the sleeper, which also frees the joiner
        sleeper.join();
        joiner.join();
        blocked.join();
    }

    /** Waits (up to 2s) for the expected state, then prints whatever the state really is. */
    private static void show(String label, Thread t, Thread.State expected) {
        long deadline = System.nanoTime() + 2_000_000_000L;
        while (t.getState() != expected && System.nanoTime() < deadline) {
            Thread.onSpinWait();
        }
        System.out.println(label + t.getState());
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
