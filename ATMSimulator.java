import java.util.Scanner;
import java.util.ArrayList;

public class ATMSimulator {

    // ============================================
    //  TRANSACTION CLASS
    //  Stores a single transaction record
    // ============================================
    static class Transaction {
        private String type;
        private double amount;
        private double balanceAfter;

        public Transaction(String type, double amount, double balanceAfter) {
            this.type         = type;
            this.amount       = amount;
            this.balanceAfter = balanceAfter;
        }

        public void display() {
            System.out.printf("  %-12s | Amount: %8.2f | Balance: %10.2f%n",
                type, amount, balanceAfter);
        }
    }

    // ============================================
    //  ACCOUNT CLASS
    //  Stores account info, balance, transactions
    // ============================================
    static class Account {
        private String accountNumber;
        private String holderName;
        private String pin;
        private double balance;
        private ArrayList<Transaction> transactions = new ArrayList<>();

        public Account(String accountNumber, String holderName, String pin, double balance) {
            this.accountNumber = accountNumber;
            this.holderName    = holderName;
            this.pin           = pin;
            this.balance       = balance;
        }

        public boolean checkPin(String inputPin) {
            return this.pin.equals(inputPin);
        }

        public void deposit(double amount) {
            if (amount <= 0) {
                System.out.println("  [!] Deposit amount must be greater than 0.");
                return;
            }
            balance += amount;
            transactions.add(new Transaction("DEPOSIT", amount, balance));
            System.out.println("  [+] Successfully deposited: " + amount);
            System.out.println("  [+] New Balance: " + balance);
        }

        public void withdraw(double amount) {
            if (amount <= 0) {
                System.out.println("  [!] Withdrawal amount must be greater than 0.");
                return;
            }
            if (amount > balance) {
                System.out.println("  [!] Insufficient balance!");
                System.out.println("  [!] Available balance: " + balance);
                return;
            }
            balance -= amount;
            transactions.add(new Transaction("WITHDRAWAL", amount, balance));
            System.out.println("  [+] Successfully withdrawn: " + amount);
            System.out.println("  [+] Remaining Balance: " + balance);
        }

        public void checkBalance() {
            System.out.println("  Account Holder : " + holderName);
            System.out.println("  Account Number : " + accountNumber);
            System.out.printf( "  Current Balance: %.2f%n", balance);
        }

        public void showHistory() {
            if (transactions.isEmpty()) {
                System.out.println("  No transactions yet.");
                return;
            }
            System.out.println("  --------------------------------------------------");
            System.out.println("  TYPE         | AMOUNT          | BALANCE AFTER");
            System.out.println("  --------------------------------------------------");
            for (Transaction t : transactions) {
                t.display();
            }
            System.out.println("  --------------------------------------------------");
        }

        public String getAccountNumber() { return accountNumber; }
        public String getHolderName()    { return holderName; }
    }

    // ============================================
    //  BANK CLASS
    //  Manages all accounts and runs the ATM menu
    // ============================================
    static class Bank {
        private ArrayList<Account> accounts = new ArrayList<>();
        private Scanner sc = new Scanner(System.in);

        public Bank() {
            // Pre-loaded demo accounts
            accounts.add(new Account("ACC-001", "Alice",   "1234", 5000.00));
            accounts.add(new Account("ACC-002", "Bob",     "5678", 3200.00));
            accounts.add(new Account("ACC-003", "Charlie", "9999", 8750.50));
        }

        private Account findAccount(String accNumber) {
            for (Account acc : accounts) {
                if (acc.getAccountNumber().equalsIgnoreCase(accNumber)) {
                    return acc;
                }
            }
            return null;
        }

        public void start() {
            printBanner();
            boolean running = true;
            while (running) {
                System.out.println("  +======================================+");
                System.out.println("  |             MAIN MENU                |");
                System.out.println("  +======================================+");
                System.out.println("  [1] Login to account");
                System.out.println("  [2] Show all accounts");
                System.out.println("  [3] Exit");
                System.out.println("  +======================================+");
                System.out.print("  Choice: ");
                String choice = sc.nextLine().trim();
                System.out.println();

                switch (choice) {
                    case "1": login();          break;
                    case "2": showAccounts();   break;
                    case "3": running = false;  break;
                    default:  System.out.println("  [!] Invalid choice. Try again.");
                }
                System.out.println();
            }
            System.out.println("  Thank you for using our ATM. Goodbye!");
        }

        private void login() {
            System.out.print("  Enter Account Number: ");
            String accNum = sc.nextLine().trim();
            Account acc   = findAccount(accNum);

            if (acc == null) {
                System.out.println("  [!] Account not found.");
                return;
            }

            System.out.print("  Enter PIN: ");
            String pin = sc.nextLine().trim();

            if (!acc.checkPin(pin)) {
                System.out.println("  [!] Incorrect PIN. Access denied.");
                return;
            }

            System.out.println();
            System.out.println("  Welcome, " + acc.getHolderName() + "!");
            atmMenu(acc);
        }

        private void atmMenu(Account acc) {
            boolean loggedIn = true;
            while (loggedIn) {
                System.out.println();
                System.out.println("  +======================================+");
                System.out.println("  |              ATM MENU                |");
                System.out.println("  +======================================+");
                System.out.println("  [1] Check Balance");
                System.out.println("  [2] Deposit");
                System.out.println("  [3] Withdraw");
                System.out.println("  [4] Transaction History");
                System.out.println("  [5] Logout");
                System.out.println("  +======================================+");
                System.out.print("  Choice: ");
                String choice = sc.nextLine().trim();
                System.out.println();

                switch (choice) {
                    case "1":
                        acc.checkBalance();
                        break;
                    case "2":
                        System.out.print("  Enter deposit amount: ");
                        try {
                            double amount = Double.parseDouble(sc.nextLine().trim());
                            acc.deposit(amount);
                        } catch (NumberFormatException e) {
                            System.out.println("  [!] Invalid amount entered.");
                        }
                        break;
                    case "3":
                        System.out.print("  Enter withdrawal amount: ");
                        try {
                            double amount = Double.parseDouble(sc.nextLine().trim());
                            acc.withdraw(amount);
                        } catch (NumberFormatException e) {
                            System.out.println("  [!] Invalid amount entered.");
                        }
                        break;
                    case "4":
                        acc.showHistory();
                        break;
                    case "5":
                        System.out.println("  Logged out successfully. Have a great day!");
                        loggedIn = false;
                        break;
                    default:
                        System.out.println("  [!] Invalid choice. Try again.");
                }
            }
        }

        private void showAccounts() {
            System.out.println("  ------------------------------------------");
            System.out.println("  ACCOUNT NUMBER  |  HOLDER NAME");
            System.out.println("  ------------------------------------------");
            for (Account acc : accounts) {
                System.out.printf("  %-16s|  %s%n",
                    acc.getAccountNumber(), acc.getHolderName());
            }
            System.out.println("  ------------------------------------------");
            System.out.println("  (Use account number + PIN to login)");
        }

        private void printBanner() {
            System.out.println();
            System.out.println("  +======================================+");
            System.out.println("  |         JAVA ATM SIMULATOR           |");
            System.out.println("  |         OOP Project in Java          |");
            System.out.println("  +======================================+");
            System.out.println();
        }
    }

    // ============================================
    //  MAIN ENTRY POINT
    // ============================================
    public static void main(String[] args) {
        new Bank().start();
    }
}
