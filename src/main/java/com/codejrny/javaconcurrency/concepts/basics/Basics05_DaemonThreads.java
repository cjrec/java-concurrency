package com.codejrny.javaconcurrency.concepts.basics;

/** The JVM exits when only daemon threads are left. It does not wait for them. */
public class Basics05_DaemonThreads {

    static void main(String[] args) throws InterruptedException {
        // A daemon thread is a background helper. The program does not stay alive for it.
        Thread daemon = new Thread(() -> {
            try {
                while (true) {             // this loop has no end
                    System.out.println("daemon: still working");
                    Thread.sleep(200);     // 200 ms pause, then the next round
                }
            } catch (InterruptedException e) {        // not used here: nobody interrupts this thread
                Thread.currentThread().interrupt();   // would set the interrupt flag again
            } finally {
                System.out.println("daemon: cleanup");   // not printed: the JVM is already gone
            }
        });
        daemon.setDaemon(true);            // must be called before start()
        daemon.start();

        Thread.sleep(500);                 // main sleeps, so that the daemon can work for a moment
        System.out.println("main: done. The JVM exits now and the daemon is cut off.");
        // Try setDaemon(false): the program then runs until you stop it.
    }   // main ends here. It was the last normal thread, so the program ends too.
}
