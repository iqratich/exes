package practice.module01;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Basics {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        try {
            int task = args.length == 0 ? number(input, "Номер задания (1–12)") : Integer.parseInt(args[0]);
            switch (task) {
                case 1 -> System.out.println("Fall seven times\nand\nstand up eight");
                case 2 -> {
                    System.out.print("Два числа: ");
                    double a = Double.parseDouble(input.next().replace(',', '.'));
                    double b = Double.parseDouble(input.next().replace(',', '.'));
                    System.out.println("Сумма: " + (a + b));
                    System.out.println("Разность: " + (a - b));
                    System.out.println("Произведение: " + (a * b));
                }
                case 3 -> {
                    int n = number(input, "Четырёхзначное число");
                    requireRange(n, 1000, 9999);
                    System.out.println(new StringBuilder(String.valueOf(n)).reverse());
                }
                case 4 -> System.out.println(greeting(number(input, "Час")));
                case 5 -> {
                    int n = number(input, "Шестизначное число");
                    requireRange(n, 100000, 999999);
                    System.out.println(digitSum(n / 1000) == digitSum(n % 1000)
                            ? "Счастливое число" : "Несчастливое число");
                }
                case 6 -> System.out.println(fizzBuzz(number(input, "Число")));
                case 7 -> System.out.println(factorial(number(input, "Число")));
                case 8 -> {
                    int a = number(input, "Первая граница");
                    int b = number(input, "Вторая граница");
                    for (long i = Math.max(2, Math.min(a, b)); i <= Math.max(a, b); i++) {
                        if (isPrime((int) i)) System.out.print(i + " ");
                    }
                    System.out.println();
                }
                case 9 -> {
                    int[] values = readArray(input);
                    long sum = 0;
                    for (int value : values) sum += value;
                    System.out.println(Arrays.toString(values));
                    System.out.println("Сумма: " + sum);
                    System.out.println("Среднее: " + (double) sum / values.length);
                }
                case 10 -> {
                    int[] values = readArray(input);
                    int target = number(input, "Искомое число");
                    int count = 0;
                    for (int value : values) {
                        if (value == target) count++;
                    }
                    System.out.println("Количество: " + count);
                }
                case 11 -> System.out.println(rangeSum(number(input, "Первая граница"),
                        number(input, "Вторая граница")));
                case 12 -> System.out.println(Arrays.toString(factorials(readArray(input))));
                default -> throw new IllegalArgumentException("Выберите задание от 1 до 12");
            }
        } catch (NumberFormatException | NoSuchElementException e) {
            System.out.println("Ошибка: проверьте введённые числа");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static int number(Scanner input, String prompt) {
        System.out.print(prompt + ": ");
        return input.nextInt();
    }

    private static int[] readArray(Scanner input) {
        int size = number(input, "Размер массива");
        if (size <= 0) throw new IllegalArgumentException("Размер должен быть положительным");
        int[] values = new int[size];
        System.out.print("Введите элементы через пробел: ");
        for (int i = 0; i < size; i++) values[i] = input.nextInt();
        return values;
    }

    private static void requireRange(int n, int min, int max) {
        if (n < min || n > max) throw new IllegalArgumentException("Введите число от " + min + " до " + max);
    }

    public static String greeting(int hour) {
        requireRange(hour, 0, 23);
        if (hour < 6) return "Good Night";
        if (hour < 13) return "Good Morning";
        if (hour < 17) return "Good Day";
        return "Good Evening";
    }

    private static int digitSum(int n) {
        return n / 100 + n / 10 % 10 + n % 10;
    }

    public static String fizzBuzz(int n) {
        requireRange(n, 1, 100);
        if (n % 15 == 0) return "Fizz Buzz";
        if (n % 3 == 0) return "Fizz";
        if (n % 5 == 0) return "Buzz";
        return String.valueOf(n);
    }

    public static BigInteger factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Факториал отрицательного числа не определён");
        BigInteger result = BigInteger.ONE;
        for (long i = 2; i <= n; i++) result = result.multiply(BigInteger.valueOf(i));
        return result;
    }

    public static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int d = 2; d <= n / d; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }

    public static long rangeSum(int a, int b) {
        long count = Math.abs((long) b - a) + 1;
        return ((long) a + b) * count / 2;
    }

    public static BigInteger[] factorials(int[] values) {
        BigInteger[] result = new BigInteger[values.length];
        for (int i = 0; i < values.length; i++) result[i] = factorial(values[i]);
        return result;
    }
}
