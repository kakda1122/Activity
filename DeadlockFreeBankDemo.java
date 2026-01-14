import java.util.concurrent.Semaphore;

class Account {
    int id;
    int balance;
    Semaphore lock;

    Account(int id, int balance) {
        this.id = id;
        this.balance = balance;
        this.lock = new Semaphore(1); // binary semaphore
    }
}

class Bank {

    // Deadlock-free transfer using LOCK ORDERING
    static void transfer(Account a1, Account a2, int amount) {

        Account firstLock;
        Account secondLock;

        // Enforce global order: smaller ID first
        if (a1.id < a2.id) {
            firstLock = a1;
            secondLock = a2;
        } else {
            firstLock = a2;
            secondLock = a1;
        }

        try {
            System.out.println(Thread.currentThread().getName()
                    + " waiting for lock on account " + firstLock.id);
            firstLock.lock.acquire();   // wait(lock[first])

            Thread.sleep(100); // simulate delay

            System.out.println(Thread.currentThread().getName()
                    + " waiting for lock on account " + secondLock.id);
            secondLock.lock.acquire();  // wait(lock[second])

            // -------- CRITICAL SECTION --------
            if (a1.balance >= amount) {
                a1.balance -= amount;
                a2.balance += amount;
                System.out.println(Thread.currentThread().getName()
                        + " transferred " + amount
                        + " from " + a1.id + " to " + a2.id);
            }
            // --------------------------------

            secondLock.lock.release();  // signal(lock[second])
            firstLock.lock.release();   // signal(lock[first])

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class DeadlockFreeBankDemo {

    public static void main(String[] args) {

        Account acc6004 = new Account(6004, 1000);
        Account acc6005 = new Account(6005, 1000);

        // Thread 1: Transfer(6005 -> 6004)
        Thread t1 = new Thread(() -> {
            Bank.transfer(acc6005, acc6004, 100);
        }, "ATM-1");

        // Thread 2: Transfer(6004 -> 6005)
        Thread t2 = new Thread(() -> {
            Bank.transfer(acc6004, acc6005, 200);
        }, "ATM-2");

        t1.start();
        t2.start();

        // Wait for threads to finish
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\nFinal Balances:");
        System.out.println("Account 6004: " + acc6004.balance);
        System.out.println("Account 6005: " + acc6005.balance);
    }
}
