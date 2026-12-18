package th.ac.cdti.rottenpotatoes.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * The three migrations and the entities on a real PostgreSQL 17 that Testcontainers starts for this
 * test class and throws away afterwards. Skipped (not failed) on a machine without a container
 * engine; runs on GitHub Actions, where Docker is available.
 */
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
class PostgresContainerTest {

  @Container
  @ServiceConnection
  static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

  @Autowired
  private MovieRepository movies;

  @Test
  void flywayMigrationsAndEntitiesAgreeOnRealPostgres() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(5, "Still terrifying."));

    MovieEntity saved = movies.save(alien);

    assertThat(saved.getId()).isNotNull();
    assertThat(movies.findByRating(Rating.R)).containsExactly(saved);
  }
}
