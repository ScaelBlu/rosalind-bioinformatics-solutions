package io.github.ScaelBlu;

import java.math.BigInteger;

public class MathUtils {

    /**
     * Calculates the permutations of a non-negative number.
     * @param n a non-negative integer.
     * @return the number os permutations.
     */
    public static BigInteger factorial(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Selection could not be less than zero.");
        }
        BigInteger factorial = BigInteger.ONE;
        for (int i=n; i>1; i--) {
            factorial = factorial.multiply(BigInteger.valueOf(i));
        }
        return factorial;
    }

    /**
     * Calculates the number of ordered k-sized selections from a set of n elements. The k must be greater than n.
     * @param n the size of the set.
     * @param k the number of elements to select.
     * @return the number of possible ordered selections.
     */
    public static BigInteger variation(long n, long k) {
        if (k > n) {
            throw new IllegalArgumentException("Could not select more element (k) than the base set (n).");
        }
        if (k < 0) {
            throw new IllegalArgumentException("Selection could not be less than zero.");
        }
        BigInteger variations = BigInteger.ONE;
        for (int i=0; i<k; i++) {
            variations = variations.multiply(BigInteger.valueOf(n-i));
        }
        return variations;
    }

    /**
     * Calculates the number of the k-sized subsets of a base set with n elements. The k must be greater than n.
     * @param n the size of the base set.
     * @param k the size of the subsets.
     * @return the number of possible subsets
     */
    public static BigInteger combination(long n, long k) {
        if (k > n) {
            throw new IllegalArgumentException("Could not select more element (k) than the base set (n).");
        }
        if (k < 0) {
            throw new IllegalArgumentException("Selection could not be less than zero.");
        }
        BigInteger combinations = BigInteger.ONE;
        for (int i=1; i<=k; i++) {
            combinations = combinations.multiply(BigInteger.valueOf(n - i + 1)).divide(BigInteger.valueOf(i));
        }
        return combinations;
    }

    /**
     * Calculates the number of ordered, k-sized selections from a multiset of n elements that may repeat infinitely.
     * @param n the size of the set.
     * @param k the number of elements to select.
     * @return the number of the possible selections with repetitions.
     */
    public static BigInteger repeatedVariation(int n, int k) {
        return BigInteger.valueOf(n).pow(k);
    }

    /**
     * Calculates the number of possible unordered k-sized subsets from a multiset containing n infinitely repeated elements.
     * @param n the number of distinct elements.
     * @param k the number of elements to select.
     * @return the number of k-sized combinations with repetition.
     */
    public static BigInteger repeatedCombination(long n, long k) {
        if (n == 0 && k == 0) return BigInteger.ONE;
        return combination(n+k-1, k);
    }

    /**
     * Calculates the nth Fibonacci number.
     * @param n the zero-based index of the Fibonacci number to calculate (0 <= n <= 92)
     * @return the nth Fibonacci number
     * @throws IllegalArgumentException if n is greater than 92
     */
    public static long getFibonacciNumber(int n) {
        if (n == 0) {
            return 0L;
        }

        if (n > 92 || n < 0) {
            throw new IllegalArgumentException("Input must be between 0 and 92 (inclusive)");
        }

        final long[][] matrix = new long[][]{{1L, 1L}, {1L, 0L}};
        long[][] result = new long[][]{{1L, 0L}, {0L, 1L}};
        final int log2n = 31 - Integer.numberOfLeadingZeros(n);
        final int residue = n-(int) Math.pow(2, log2n);

        for (int i = 0; i <= log2n; i++) {
            if (i == 0) {
                result = multiplyMatrices(result, matrix);
            } else {
                result = multiplyMatrices(result, result);
            }
        }

        for (int i = 0; i < residue; i++) {
            result = multiplyMatrices(result, matrix);
        }

        return result[0][1];
    }

    /**
     * Multiplies two 2x2 matrices.
     * @param m1 the first matrix
     * @param m2 the second matrix
     * @return a new matrix containing the product of the two matrices
     */
    private static long[][] multiplyMatrices(long[][] m1, long[][] m2) {
        return new long[][]{
                {m1[0][0]*m2[0][0] + m1[0][1]*m2[1][0],
                m1[0][0]*m2[0][1] + m1[0][1]*m2[1][1]},
                {m1[1][0]*m2[0][0] + m1[1][1]*m2[1][0],
                m1[1][0]*m2[0][1] + m1[1][1]*m2[1][1]}
        };
    }
}
