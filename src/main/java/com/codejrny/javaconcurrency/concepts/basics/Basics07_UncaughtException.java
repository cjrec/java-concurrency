package com.codejrny.javaconcurrency.concepts.basics;

/** An exception ends only the thread that threw it. The caller's try/catch never sees it. */
public class Basics07_UncaughtException {

    static void main(String[] args) throws InterruptedException {
        // The worker does only one thing: it throws an exception. Nobody catches it in this thread.
        Thread worker = new Thread(() -> {
            throw new IllegalStateException("boom");   // the code of the worker stops here
        }, "worker");                                  // the name of the thread

        // Without a handler, the JVM just prints the stack trace to System.err.
        // With a handler, the JVM calls this code instead. t is the thread, e is the exception.
        // The worker thread runs the handler itself. After that, the worker ends.
        worker.setUncaughtExceptionHandler((t, e) ->
                System.out.println("handler: " + t.getName() + " died with: " + e.getMessage()));

        try {
            worker.start();                // only starts the worker. The exception is not thrown here.
            worker.join();                 // waits until the worker has ended. main gets no exception.
        } catch (IllegalStateException e) {                // only for exceptions in the main thread
            System.out.println("main caught it");          // never printed
        }
        System.out.println("main: still running");         // the exception did not stop main
    }   // main ends here. The worker ended before that, so no thread is left and the program ends.
}
