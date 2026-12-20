package practice.module02.part3;

import java.util.Arrays;

public class GenericMethods {
    public static <T extends Comparable<? super T>> T maxOfThree(T a, T b, T c) {
        T best = a.compareTo(b) >= 0 ? a : b;
        return best.compareTo(c) >= 0 ? best : c;
    }

    public static <T extends Comparable<? super T>> T minOfFive(T a, T b, T c, T d, T e) {
        T best = a;
        if (b.compareTo(best) < 0) best = b;
        if (c.compareTo(best) < 0) best = c;
        if (d.compareTo(best) < 0) best = d;
        if (e.compareTo(best) < 0) best = e;
        return best;
    }

    private static void requireElements(Object[] values) {
        if (values.length == 0) throw new IllegalArgumentException("Пустой массив");
    }

    public static <T extends Number> double average(T[] values) {
        requireElements(values);
        double sum = 0;
        for (T value : values) sum += value.doubleValue();
        return sum / values.length;
    }

    public static <T extends Comparable<? super T>> T max(T[] values) {
        requireElements(values);
        T best = values[0];
        for (T value : values) {
            if (value.compareTo(best) > 0) best = value;
        }
        return best;
    }

    public static <T extends Comparable<? super T>> T min(T[] values) {
        requireElements(values);
        T best = values[0];
        for (T value : values) {
            if (value.compareTo(best) < 0) best = value;
        }
        return best;
    }

    // Сортировка вставками по возрастанию.
    public static <T extends Comparable<? super T>> void sort(T[] values) {
        for (int i = 1; i < values.length; i++) {
            T current = values[i];
            int j = i;
            while (j > 0 && values[j - 1].compareTo(current) > 0) {
                values[j] = values[j - 1];
                j--;
            }
            values[j] = current;
        }
    }

    // Входной массив должен быть отсортирован по возрастанию.
    public static <T extends Comparable<? super T>> int binarySearch(T[] values, T key) {
        int left = 0;
        int right = values.length - 1;
        while (left <= right) {
            int middle = left + (right - left) / 2;
            int comparison = values[middle].compareTo(key);
            if (comparison == 0) return middle;
            if (comparison < 0) left = middle + 1;
            else right = middle - 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        Integer[] numbers = {8, 2, 4, 1, 5};
        System.out.println("1. Максимум трёх: " + maxOfThree(1.5, 4.5, 2.0));
        System.out.println("2. Минимум пяти: " + minOfFive("В", "Б", "А", "Г", "Д"));
        System.out.println("Массив: " + Arrays.toString(numbers));
        System.out.println("3. Среднее: " + average(numbers));
        System.out.println("4. Максимум: " + max(numbers));
        System.out.println("5. Минимум: " + min(numbers));
        sort(numbers);
        System.out.println("6. После сортировки: " + Arrays.toString(numbers));
        System.out.println("7. Индекс числа 5: " + binarySearch(numbers, 5));
    }
}
