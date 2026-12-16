package th.ac.cdti.rottenpotatoes.kata;

/** String calculator kata: sums the numbers in a string separated by commas or newlines. */
public final class StringCalculator {

  private StringCalculator() {}

  /** Returns 0 for the empty string, or the integer value of a single number. */
  public static int add(String numbers) {
    if (numbers.isEmpty()) {
      return 0;
    }
    return Integer.parseInt(numbers);
  }
}
