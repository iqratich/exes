package practice.module02.part1;

import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ObjectsDemo {
    static String read(Scanner in, String label) {
        System.out.print(label + ": ");
        if (!in.hasNextLine()) throw new IllegalArgumentException("Недостаточно данных");
        String value = in.nextLine().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Заполните поле «" + label + "»");
        return value;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        try {
            String choice = args.length == 0 ? read(in, "1 — человек, 2 — город, 3 — страна, 4 — дробь") : args[0];
            switch (choice) {
                case "1" -> {
                    Person person = new Person();
                    person.input(in);
                    person.print();
                }
                case "2" -> {
                    City city = new City();
                    city.input(in);
                    city.print();
                }
                case "3" -> {
                    Country country = new Country();
                    country.input(in);
                    country.print();
                }
                case "4" -> {
                    System.out.println("Первая дробь");
                    Fraction a = Fraction.input(in);
                    System.out.println("Вторая дробь");
                    Fraction b = Fraction.input(in);
                    System.out.print("Сумма: ");
                    a.add(b).print();
                    System.out.print("Разность: ");
                    a.subtract(b).print();
                    System.out.print("Произведение: ");
                    a.multiply(b).print();
                    System.out.println("Частное: " + a.divide(b));
                }
                default -> System.out.println("Выберите номер от 1 до 4");
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            System.out.println("Ошибка: неверный формат числа или даты");
        } catch (IllegalArgumentException | ArithmeticException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
