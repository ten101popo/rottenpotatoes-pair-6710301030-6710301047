package th.ac.cdti.rottenpotatoes.kata;

import java.util.Arrays;

/** String calculator kata: sums the numbers in a string separated by commas or newlines. */
public final class StringCalculator {

  private StringCalculator() {}

  /** Returns 0 for empty input, otherwise the sum of comma- or newline-separated integers. */
  public static int add(String numbers) {
    if (numbers.isEmpty()) {
      return 0;
    }
    return Arrays.stream(numbers.split("[,\n]")).mapToInt(Integer::parseInt).sum();
  }
}
