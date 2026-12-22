public class Main {
    public static void main(String[] args) {
        checkAccounts();
        checkPoints();
    }

    private static void checkAccounts() {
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

    private static void checkPoints() {
        Point p1 = new Point();
        Point p2 = new Point(3, 4);
        System.out.println(p1);
        System.out.println(p2);
        System.out.println(p1.distanceTo(p2));
        System.out.println(new Point(1, 2).equals(new Point(1, 2))); // true
        System.out.println("Создано точек: " + Point.getCount());     // 4
    }
}
