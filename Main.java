class InsufficientFundsException extends Exception {
    private final double shortfall;

    public InsufficientFundsException(String message, double shortfall) {
        super(message);
        this.shortfall = shortfall;
    }

    public double getShortfall() {
        return shortfall;
    }
}

class BankAccount {
    private final String number;
    private final String owner;
    private double balance;

    public BankAccount(String number, String owner, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.number = number;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Сумма пополнения должна быть положительной, получено: " + amount);
        }
        balance += amount;
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Сумма списания должна быть положительной, получено: " + amount);
        }
        if (amount > balance) {
            throw new InsufficientFundsException(
                    String.format("Недостаточно средств на счёте %s: нужно %.2f, доступно %.2f",
                            number, amount, balance),
                    amount - balance);
        }
        balance -= amount;
    }

    public void transfer(BankAccount to, double amount) throws InsufficientFundsException {
        if (to == null) {
            throw new IllegalArgumentException("Счёт-получатель не может быть null");
        }
        if (to == this) {
            throw new IllegalArgumentException("Нельзя перевести деньги на тот же счёт");
        }
        withdraw(amount);
        to.deposit(amount);
    }

    public String getNumber() { return number; }
    public String getOwner() { return owner; }
    public double getBalance() { return balance; }

    @Override
    public String toString() {
        return String.format("BankAccount[%s, %s, баланс=%.2f]", number, owner, balance);
    }
}

public class Main {
    public static void main(String[] args) {
        BankAccount alice = new BankAccount("001", "Алиса", 1000.0);
        BankAccount bob   = new BankAccount("002", "Боб",   500.0);

        System.out.println("До операций:");
        System.out.println("  " + alice);
        System.out.println("  " + bob);

        try {
            alice.deposit(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка пополнения: " + e.getMessage());
        }

        try {
            alice.withdraw(5000);
        } catch (InsufficientFundsException e) {
            System.out.println("Ошибка списания: " + e.getMessage()
                    + " (не хватает " + e.getShortfall() + ")");
        }

        try {
            alice.transfer(bob, 2000);
        } catch (InsufficientFundsException e) {
            System.out.println("Ошибка перевода: " + e.getMessage());
        }

        System.out.println("\nПосле неудачных операций (балансы не изменились):");
        System.out.println("  " + alice);
        System.out.println("  " + bob);

        try {
            alice.transfer(bob, 300);
        } catch (InsufficientFundsException e) {
            System.out.println("Ошибка перевода: " + e.getMessage());
        }
        System.out.println("\nПосле успешного перевода 300:");
        System.out.println("  " + alice);
        System.out.println("  " + bob);
    }
}