package th.ac.cdti.rottenpotatoes.domain;

/** Motion picture content ratings supported by Rotten Potatoes. */
public enum Rating {
  G("G"),
  PG("PG"),
  PG13("PG-13"),
  R("R"),
  NC17("NC-17");

  private final String label;

  Rating(String label) {
    this.label = label;
  }

  /** Returns the poster label such as {@code "PG-13"}. */
  public String label() {
    return label;
  }

  /** Looks up the rating matching {@code label}, or throws if unknown. */
  public static Rating fromLabel(String label) {
    for (Rating r : values()) {
      if (r.label.equals(label)) {
        return r;
      }
    }
    throw new IllegalArgumentException("unknown rating: " + label);
  }
}
