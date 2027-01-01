package com.codejrny.javaconcurrency.concepts.basics;

/** {@code start()} creates a new thread. {@code run()} is just a normal method call. */
public class Basics01_StartVsRun {

    static void main(String[] args) throws InterruptedException {
        Runnable task = () ->
                System.out.println("  running on: " + Thread.currentThread().getName());

        System.out.println("Calling run():");
        new Thread(task, "worker").run();      // no new thread: runs on main

        System.out.println("Calling start():");
        Thread worker = new Thread(task, "worker");
        worker.start();                        // new thread: runs on worker
        worker.join();                         // wait for it to finish

        System.out.println("Calling start() again:");
        try {
            worker.start();                    // a thread can be started only once
        } catch (IllegalThreadStateException e) {
            System.out.println("  " + e.getClass().getSimpleName());
        }
    }
}
