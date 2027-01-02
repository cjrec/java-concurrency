package com.codejrny.javaconcurrency.concepts.basics;

/**
 * Five buyers, one ticket. The answer depends on timing, which is a race condition.
 *
 * <p>The short sleep between "check" and "act" only makes the bug show up every time.
 * Without it the bug is still there, just rare.
 */
public class Basics06_RaceCondition {

    // static: there is only one of each, and all threads use the same one.
    private static int tickets;    // how many tickets are left
    private static int sold;       // how many times a ticket was sold

    static void main(String[] args) throws InterruptedException {
        // The part with :: is a method reference. It tells sell() which method the buyers should run.
        System.out.println("Without a lock: sold " + sell(Basics06_RaceCondition::buyUnsafe) + " of 1 ticket");
        System.out.println("With a lock:    sold " + sell(Basics06_RaceCondition::buySafe) + " of 1 ticket");
    }   // main ends here. sell() waited for all buyers, so no thread is left and the program ends.

    // No lock: all buyers can be in this method at the same time.
    private static void buyUnsafe() {
        if (tickets > 0) {                     // check: is a ticket left?
            pause();                           // every buyer passes the check before anyone pays
            recordSale();                      // act: sell it, without a second check
        }
    }

    // synchronized: a thread needs the lock to come in, and it gives the lock back at the end.
    // One lock covers the check AND the act, so buyers go one at a time.
    private static synchronized void buySafe() {
        if (tickets > 0) {                     // only the first buyer still finds a ticket
            pause();                           // sleeping does not give the lock back
            recordSale();                      // needs the same lock, and this thread already has it
        }
    }

    // Synchronized so the count itself is exact. That does not fix buyUnsafe():
    // the check happened outside the lock.
    private static synchronized void recordSale() {
        tickets--;
        sold++;
    }

    // Starts five buyers, waits for all of them, and returns how many tickets they bought.
    private static int sell(Runnable buyer) throws InterruptedException {
        tickets = 1;                           // every round begins with one ticket
        sold = 0;
        Thread[] buyers = new Thread[5];
        for (int i = 0; i < buyers.length; i++) {
            buyers[i] = new Thread(buyer);     // each thread runs the same method
            buyers[i].start();
        }
        for (Thread t : buyers) {
            t.join();                          // main waits here until this buyer is finished
        }
        return sold;                           // all five are finished, so this number is final
    }

    // Sleeps for 100 ms. It stands for the time that a real payment needs.
    private static void pause() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {        // not used here: nobody interrupts the buyers
            Thread.currentThread().interrupt();   // would set the interrupt flag again
        }
    }
}
