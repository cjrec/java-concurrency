package com.codejrny.javaconcurrency.concepts.basics;

/**
 * Five buyers, one ticket. The answer depends on timing, which is a race condition.
 *
 * <p>The short sleep between "check" and "act" only makes the bug show up every time.
 * Without it the bug is still there, just rare.
 */
public class Basics06_RaceCondition {

    private static int tickets;
    private static int sold;

    static void main(String[] args) throws InterruptedException {
        System.out.println("Without a lock: sold " + sell(Basics06_RaceCondition::buyUnsafe) + " of 1 ticket");
        System.out.println("With a lock:    sold " + sell(Basics06_RaceCondition::buySafe) + " of 1 ticket");
    }

    private static void buyUnsafe() {
        if (tickets > 0) {                     // check
            pause();                           // every buyer passes the check before anyone pays
            recordSale();                      // act
        }
    }

    // One lock covers the check AND the act, so buyers go one at a time.
    private static synchronized void buySafe() {
        if (tickets > 0) {
            pause();
            recordSale();
        }
    }

    // Synchronized so the count itself is exact. That does not fix buyUnsafe():
    // the check happened outside the lock.
    private static synchronized void recordSale() {
        tickets--;
        sold++;
    }

    private static int sell(Runnable buyer) throws InterruptedException {
        tickets = 1;
        sold = 0;
        Thread[] buyers = new Thread[5];
        for (int i = 0; i < buyers.length; i++) {
            buyers[i] = new Thread(buyer);
            buyers[i].start();
        }
        for (Thread t : buyers) {
            t.join();
        }
        return sold;
    }

    private static void pause() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
