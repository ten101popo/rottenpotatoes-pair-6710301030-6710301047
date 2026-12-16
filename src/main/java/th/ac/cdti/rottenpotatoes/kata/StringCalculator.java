package th.ac.cdti.rottenpotatoes.kata;

/** String calculator kata: sums the numbers in a string separated by commas or newlines. */
public final class StringCalculator {

  private StringCalculator() {}

  /** Returns 0 for empty input, the value of one number, or the sum of two comma-separated ones. */
  public static int add(String numbers) {
    if (numbers.isEmpty()) {
      return 0;
    }
    int comma = numbers.indexOf(',');
    if (comma >= 0) {
      return Integer.parseInt(numbers.substring(0, comma))
          + Integer.parseInt(numbers.substring(comma + 1));
    }
    return Integer.parseInt(numbers);
  }
}
