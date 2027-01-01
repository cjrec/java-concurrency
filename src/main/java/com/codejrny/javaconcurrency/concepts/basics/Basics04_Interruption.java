package com.codejrny.javaconcurrency.concepts.basics;

/** {@code interrupt()} is a polite request. The thread must cooperate for it to stop. */
public class Basics04_Interruption {

    static void main(String[] args) throws InterruptedException {
        // Case 1: a busy thread has to check the flag itself.
        Thread busy = new Thread(() -> {
            // The loop runs until another thread interrupts this thread.
            while (!Thread.currentThread().isInterrupted()) {
                Thread.onSpinWait();       // does nothing, only tells the processor that we wait
            }
            System.out.println("busy:     saw the interrupt flag, stopping");
        });                                // no more code, so the thread is finished
        stopAfterAMoment(busy);            // returns when busy is finished

        // Case 2: a sleeping or waiting thread is woken by InterruptedException.
        Thread sleeping = new Thread(() -> {
            try {
                Thread.sleep(60_000);      // one minute, but the interrupt ends it after about 100 ms
            } catch (InterruptedException e) {
                System.out.println("sleeping: woken early, flag is now "
                        + Thread.currentThread().isInterrupted());   // false: throwing clears it
                Thread.currentThread().interrupt();                  // put it back for callers
                System.out.println("sleeping: flag restored to "
                        + Thread.currentThread().isInterrupted());   // true: reading does not clear it
            }
        });                                // no more code, so the thread is finished
        stopAfterAMoment(sleeping);

        // Case 3: a thread that never checks simply carries on.
        Thread stubborn = new Thread(() -> {
            long end = System.nanoTime() + 500_000_000L;   // now + 500 ms, in nanoseconds
            while (System.nanoTime() < end) {
                Thread.onSpinWait();       // never looks at the interrupt flag
            }
            System.out.println("stubborn: finished all my work, ignored the interrupt");
        });                                // finished after 500 ms, because its work is done
        stopAfterAMoment(stubborn);
    }   // main ends here. The three threads are already finished, so the program ends too.

    // main runs this method, once for each thread.
    private static void stopAfterAMoment(Thread t) throws InterruptedException {
        t.start();
        Thread.sleep(100);                 // main sleeps, so that t has time to begin its work
        t.interrupt();                     // sets the interrupt flag of t, and does not stop t
        t.join();                          // main waits until t is finished
    }
}
