public class BankAccount {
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
