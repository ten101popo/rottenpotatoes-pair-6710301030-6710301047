package th.ac.cdti.rottenpotatoes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;

/**
 * The service over a database, written before any JPA code. {@code @DataJpaTest} loads JPA, Flyway
 * and the test database (H2); {@code @Import} adds the one service bean. Each test is rolled back.
 */
@DataJpaTest
@Import(MovieService.class)
class MovieServiceTest {

  @Autowired
  private MovieService service;

  @Autowired
  private TestEntityManager em;

  private final Movie alien = new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25));

  @Test
  void addedMovieIsListed() {
    long id = service.add(alien).id();
    em.flush();
    em.clear();

    assertThat(service.all()).extracting(StoredMovie::id).containsExactly(id);
  }

  @Test
  void updateChangesTheStoredMovie() {
    long id = service.add(alien).id();

    service.update(id, new Movie("Alien (1979)", Rating.R, "", LocalDate.of(1979, 5, 25)));
    em.flush();
    em.clear();

    assertThat(service.get(id).movie().title()).isEqualTo("Alien (1979)");
  }

  @Test
  void deleteOfAnUnknownIdThrows() {
    assertThatThrownBy(() -> service.delete(999L)).isInstanceOf(MovieNotFoundException.class);
  }
}
