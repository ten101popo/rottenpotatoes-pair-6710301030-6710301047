package th.ac.cdti.rottenpotatoes.domain;

import java.util.Objects;

/**
 * A registered or visiting moviegoer.
 *
 * @param name display name
 * @param email contact email address
 */
public record Moviegoer(String name, String email) {

  /** Validates that name is not blank and email contains {@code @}. */
  public Moviegoer {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(email, "email");
    if (name.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    if (!email.contains("@")) {
      throw new IllegalArgumentException("email must contain @");
    }
  }
}
