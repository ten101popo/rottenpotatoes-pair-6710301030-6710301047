package th.ac.cdti.rottenpotatoes.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/** The M:N association through the {@code watchlist} join table, read back from the database. */
@DataJpaTest
class WatchlistTest {

  @Autowired
  private MovieRepository movies;

  @Autowired
  private MoviegoerRepository moviegoers;

  @Autowired
  private TestEntityManager em;

  @Test
  void watchlistWithTwoMoviesReadsBackBothByEmail() {
    MovieEntity alien = movies.save(
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25))));
    MovieEntity aladdin = movies.save(
        new MovieEntity(new Movie("Aladdin", Rating.G, "", LocalDate.of(1992, 11, 25))));
    MoviegoerEntity alice = new MoviegoerEntity(new Moviegoer("Alice", "alice@example.com"));
    alice.watch(alien);
    alice.watch(aladdin);
    alice.watch(aladdin);

    moviegoers.save(alice);
    em.flush();
    em.clear();

    MoviegoerEntity reloaded = moviegoers.findByEmail("alice@example.com").orElseThrow();
    assertThat(reloaded.getWatchlist())
        .extracting(MovieEntity::getTitle)
        .containsExactlyInAnyOrder("Alien", "Aladdin");
  }
}
