
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Simple ATM Simulation
 * Task 3 — Loops, Conditions & Basic Methods
 *
 * Compile : javac ATM.java
 * Run     : java ATM
 */

// ── Transaction record ────────────────────────────────────────────────────────
class Transaction {
    String type;
    double amount;
    double balanceAfter;

    Transaction(String type, double amount, double balanceAfter) {
        this.type         = type;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
    }

    @Override
    public String toString() {
        return String.format("  %-12s  %s%8.2f   Balance: ₹%.2f",
            type,
            type.equals("DEPOSIT") ? "+" : type.equals("WITHDRAW") ? "-" : " ",
            amount,
            balanceAfter);
    }
}

// ── Account class ─────────────────────────────────────────────────────────────
class Account {
    private String holderName;
    private String accountNo;
    private String pin;
    private double balance;
    private ArrayList<Transaction> history = new ArrayList<>();

    Account(String holderName, String accountNo, String pin, double balance) {
        this.holderName = holderName;
        this.accountNo  = accountNo;
        this.pin        = pin;
        this.balance    = balance;
    }

    // ── Getters ───────────────────────────────────────────────
    String getHolderName() { return holderName; }
    String getAccountNo()  { return accountNo;  }
    double getBalance()    { return balance;    }

    // ── PIN validation ────────────────────────────────────────
    boolean validatePin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    // ── Deposit ───────────────────────────────────────────────
    String deposit(double amount) {
        if (amount <= 0)       return "ERROR: Deposit amount must be greater than zero.";
        if (amount > 100000)   return "ERROR: Maximum deposit limit is ₹1,00,000 per transaction.";

        balance += amount;
        history.add(new Transaction("DEPOSIT", amount, balance));
        return "SUCCESS";
    }

    // ── Withdraw ──────────────────────────────────────────────
    String withdraw(double amount) {
        if (amount <= 0)        return "ERROR: Withdrawal amount must be greater than zero.";
        if (amount > 20000)     return "ERROR: Maximum withdrawal limit is ₹20,000 per transaction.";
        if (amount > balance)   return "ERROR: Insufficient balance.";
        if (amount % 100 != 0) return "ERROR: Amount must be in multiples of ₹100.";

        balance -= amount;
        history.add(new Transaction("WITHDRAW", amount, balance));
        return "SUCCESS";
    }

    // ── Mini statement ────────────────────────────────────────
    void printMiniStatement() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║            MINI STATEMENT                    ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Account  : %-31s║%n", accountNo);
        System.out.printf ("  ║  Holder   : %-31s║%n", holderName);
        System.out.println("  ╠══════════════════════════════════════════════╣");

        if (history.isEmpty()) {
            System.out.println("  ║  No transactions found.                      ║");
        } else {
            // Show last 5 transactions
            int start = Math.max(0, history.size() - 5);
            for (int i = start; i < history.size(); i++) {
                System.out.printf("  ║  %-43s║%n", history.get(i).toString().substring(2));
            }
        }

        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Current Balance : ₹%-24.2f║%n", balance);
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }
}

// ── ATM class ─────────────────────────────────────────────────────────────────
class ATM {
    private Account currentAccount;
    private Scanner sc;
    private boolean sessionActive = false;

    // Pre-loaded demo accounts
    private Account[] accounts = {
        new Account("Ravi Kumar",   "SBI-001234", "1234", 15000.00),
        new Account("Priya Sharma", "SBI-005678", "5678", 42500.50),
        new Account("Arjun Mehta",  "SBI-009012", "9012",  8200.00),
    };

    ATM(Scanner sc) { this.sc = sc; }

    // ── Find account by number ────────────────────────────────
    private Account findAccount(String accNo) {
        for (Account acc : accounts) {
            if (acc.getAccountNo().equals(accNo)) return acc;
        }
        return null;
    }

    // ── Get valid double input ────────────────────────────────
    private double getAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("\n  ⚠  Invalid input. Please enter a number.\n");
            }
        }
    }

    // ── Welcome screen ────────────────────────────────────────
    private void showWelcome() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║                                              ║");
        System.out.println("  ║        🏦  STATE BANK ATM  🏦               ║");
        System.out.println("  ║                                              ║");
        System.out.println("  ║        Insert your Card to begin             ║");
        System.out.println("  ║        (Enter Account Number)                ║");
        System.out.println("  ║                                              ║");
        System.out.println("  ║   Demo Accounts:                             ║");
        System.out.println("  ║   SBI-001234  PIN: 1234  (Ravi Kumar)        ║");
        System.out.println("  ║   SBI-005678  PIN: 5678  (Priya Sharma)      ║");
        System.out.println("  ║   SBI-009012  PIN: 9012  (Arjun Mehta)       ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    // ── Main ATM menu ─────────────────────────────────────────
    private void showMenu() {
        System.out.println();
        System.out.println("  ┌──────────────────────────────────┐");
        System.out.printf ("  │  Welcome, %-22s│%n",
                           currentAccount.getHolderName() + "  ");
        System.out.println("  ├──────────────────────────────────┤");
        System.out.println("  │  1.  Check Balance               │");
        System.out.println("  │  2.  Deposit Amount              │");
        System.out.println("  │  3.  Withdraw Amount             │");
        System.out.println("  │  4.  Mini Statement              │");
        System.out.println("  │  5.  Exit / Eject Card           │");
        System.out.println("  └──────────────────────────────────┘");
    }

    // ── Check balance ─────────────────────────────────────────
    private void checkBalance() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════╗");
        System.out.println("  ║         BALANCE ENQUIRY          ║");
        System.out.println("  ╠══════════════════════════════════╣");
        System.out.printf ("  ║  Account  : %-19s║%n", currentAccount.getAccountNo());
        System.out.printf ("  ║  Balance  : ₹%-18.2f║%n", currentAccount.getBalance());
        System.out.println("  ╚══════════════════════════════════╝");
    }

    // ── Deposit flow ──────────────────────────────────────────
    private void depositFlow() {
        System.out.println("\n  ── DEPOSIT ──────────────────────────────");
        double amount = getAmount("  Enter deposit amount : ₹");
        String result = currentAccount.deposit(amount);

        if (result.equals("SUCCESS")) {
            System.out.println("\n  ✔  ₹" + String.format("%.2f", amount)
                             + " deposited successfully.");
            System.out.printf("  Updated Balance: ₹%.2f%n",
                             currentAccount.getBalance());
        } else {
            System.out.println("\n  ✘  " + result.replace("ERROR: ", ""));
        }
    }

    // ── Withdraw flow ─────────────────────────────────────────
    private void withdrawFlow() {
        System.out.println("\n  ── WITHDRAWAL ───────────────────────────");
        System.out.printf("  Available Balance: ₹%.2f%n",
                         currentAccount.getBalance());
        double amount = getAmount("  Enter withdrawal amount : ₹");
        String result = currentAccount.withdraw(amount);

        if (result.equals("SUCCESS")) {
            System.out.println("\n  ✔  ₹" + String.format("%.0f", amount)
                             + " dispensed. Please collect your cash.");
            System.out.printf("  Remaining Balance: ₹%.2f%n",
                             currentAccount.getBalance());
        } else {
            System.out.println("\n  ✘  " + result.replace("ERROR: ", ""));
        }
    }

    // ── Login flow ────────────────────────────────────────────
    private boolean loginFlow() {
        System.out.print("\n  Enter Account Number : ");
        String accNo = sc.nextLine().trim().toUpperCase();

        Account acc = findAccount(accNo);
        if (acc == null) {
            System.out.println("  ✘  Account not found. Please check your card.\n");
            return false;
        }

        // PIN — 3 attempts
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("  Enter PIN            : ");
            String pin = sc.nextLine().trim();

            if (acc.validatePin(pin)) {
                currentAccount = acc;
                sessionActive  = true;
                return true;
            }

            attempts++;
            int remaining = 3 - attempts;
            if (remaining > 0) {
                System.out.println("  ✘  Incorrect PIN. " + remaining
                                 + " attempt(s) remaining.\n");
            }
        }

        System.out.println("  ✘  Card blocked after 3 failed attempts."
                         + " Contact your bank.\n");
        return false;
    }

    // ── Start ATM session ─────────────────────────────────────
    void start() {
        System.out.println("\n  ════════════════════════════════════════");
        System.out.println("       STATE BANK ATM — SIMULATION");
        System.out.println("  ════════════════════════════════════════");

        while (true) {
            showWelcome();

            System.out.print("\n  Press ENTER to insert card (or type 'quit' to power off): ");
            String cmd = sc.nextLine().trim().toLowerCase();
            if (cmd.equals("quit")) {
                System.out.println("\n  ATM powered off. Goodbye!\n");
                break;
            }

            if (!loginFlow()) continue;

            // ── Session loop ──────────────────────────────────
            while (sessionActive) {
                showMenu();
                System.out.print("  Select option (1-5): ");
                String choice = sc.nextLine().trim();

                switch (choice) {
                    case "1":
                        checkBalance();
                        break;

                    case "2":
                        depositFlow();
                        break;

                    case "3":
                        withdrawFlow();
                        break;

                    case "4":
                        currentAccount.printMiniStatement();
                        break;

                    case "5":
                        System.out.println("\n  Card ejected. Thank you, "
                                         + currentAccount.getHolderName()
                                         + "! Have a great day.\n");
                        System.out.println("  ════════════════════════════════════════\n");
                        currentAccount = null;
                        sessionActive  = false;
                        break;

                    default:
                        System.out.println("\n  ⚠  Invalid option. Choose between 1 and 5.");
                }
            }
        }
    }
}

// ── Entry point ───────────────────────────────────────────────────────────────
public class ATMSimulation {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ATM atm = new ATM(sc);
        atm.start();
        sc.close();
    }
}
