package com.codejrny.javaconcurrency.concepts.basics;

/** {@code interrupt()} is a polite request. The thread must cooperate for it to stop. */
public class Basics04_Interruption {

    static void main(String[] args) throws InterruptedException {
        // Case 1: a busy thread has to check the flag itself.
        Thread busy = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.onSpinWait();
            }
            System.out.println("busy:     saw the interrupt flag, stopping");
        });
        stopAfterAMoment(busy);

        // Case 2: a sleeping or waiting thread is woken by InterruptedException.
        Thread sleeping = new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                System.out.println("sleeping: woken early, flag is now "
                        + Thread.currentThread().isInterrupted());   // false: throwing clears it
                Thread.currentThread().interrupt();                  // put it back for callers
                System.out.println("sleeping: flag restored to "
                        + Thread.currentThread().isInterrupted());
            }
        });
        stopAfterAMoment(sleeping);

        // Case 3: a thread that never checks simply carries on.
        Thread stubborn = new Thread(() -> {
            long end = System.nanoTime() + 500_000_000L;
            while (System.nanoTime() < end) {
                Thread.onSpinWait();           // never looks at the interrupt flag
            }
            System.out.println("stubborn: finished all my work, ignored the interrupt");
        });
        stopAfterAMoment(stubborn);
    }

    private static void stopAfterAMoment(Thread t) throws InterruptedException {
        t.start();
        Thread.sleep(100);
        t.interrupt();
        t.join();
    }
}
