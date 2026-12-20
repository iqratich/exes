package practice.module02.part1;

import java.math.BigInteger;
import java.util.Scanner;

public final class Fraction {
    private BigInteger numerator;
    private BigInteger denominator;

    public Fraction(long numerator, long denominator) {
        this(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
    }

    public Fraction(BigInteger numerator, BigInteger denominator) {
        setNumerator(numerator);
        setDenominator(denominator);
    }

    public BigInteger getNumerator() { return numerator; }
    public BigInteger getDenominator() { return denominator; }

    public void setNumerator(BigInteger value) {
        numerator = value;
    }

    public void setDenominator(BigInteger value) {
        if (value.signum() == 0) throw new IllegalArgumentException("Нулевой знаменатель");
        denominator = value;
    }

    public static Fraction input(Scanner in) {
        return new Fraction(new BigInteger(ObjectsDemo.read(in, "Числитель")),
                new BigInteger(ObjectsDemo.read(in, "Знаменатель")));
    }

    public void print() {
        System.out.println(this);
    }

    @Override public String toString() {
        BigInteger divisor = numerator.gcd(denominator);
        if (denominator.signum() < 0) divisor = divisor.negate();
        return numerator.divide(divisor) + "/" + denominator.divide(divisor);
    }

    public Fraction add(Fraction other) {
        return new Fraction(numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    public Fraction subtract(Fraction other) {
        return add(new Fraction(other.numerator.negate(), other.denominator));
    }

    public Fraction multiply(Fraction other) {
        return new Fraction(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    public Fraction divide(Fraction other) {
        if (other.numerator.signum() == 0) throw new ArithmeticException("Деление на ноль");
        return multiply(new Fraction(other.denominator, other.numerator));
    }
}
