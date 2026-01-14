import java.util.concurrent.Semaphore;

class Account {
    int id;
    int balance;
    Semaphore lock;

    Account(int id, int balance) {
        this.id = id;
        this.balance = balance;
        this.lock = new Semaphore(1);
    }
}

class Bank {

    // EXACTLY like the slide
    static void transfer(Account a1, Account a2, int amount) {
        try {
            System.out.println(Thread.currentThread().getName()
                    + " waiting for lock on account " + a1.id);
            a1.lock.acquire(); // wait(lock[a1])

            Thread.sleep(100); // force timing problem

            System.out.println(Thread.currentThread().getName()
                    + " waiting for lock on account " + a2.id);
            a2.lock.acquire(); // wait(lock[a2])

            // -------- CRITICAL SECTION --------
            a1.balance -= amount;
            a2.balance += amount;
            System.out.println("Transfer completed");
            // --------------------------------

            a2.lock.release(); // signal(lock[a2])
            a1.lock.release(); // signal(lock[a1])

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class DeadlockDarkSideDemo {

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
    }
}
