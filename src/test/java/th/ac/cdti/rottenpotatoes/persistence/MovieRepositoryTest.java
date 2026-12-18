package th.ac.cdti.rottenpotatoes.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * Slice test for the repository: only JPA, Flyway and the test database (H2) load, no web layer.
 * Each test runs in a transaction that is rolled back, so the table is empty again afterwards.
 */
@DataJpaTest
class MovieRepositoryTest {

  @Autowired
  private MovieRepository movies;

  @BeforeEach
  void threeMovies() {
    movies.save(new MovieEntity(new Movie("Aladdin", Rating.G, "", LocalDate.of(1992, 11, 25))));
    movies.save(new MovieEntity(
        new Movie("The Terminator", Rating.R, "", LocalDate.of(1984, 10, 26))));
    movies.save(new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25))));
  }

  @Test
  void saveAssignsAnIdFromTheDatabase() {
    MovieEntity saved = movies.save(
        new MovieEntity(new Movie("The Help", Rating.PG13, "", LocalDate.of(2011, 8, 10))));

    assertThat(saved.getId()).isNotNull();
    assertThat(movies.findById(saved.getId())).isPresent();
  }

  @Test
  void findByRatingReturnsOnlyMoviesWithThatRating() {
    assertThat(movies.findByRating(Rating.R))
        .extracting(MovieEntity::getTitle)
        .containsExactlyInAnyOrder("The Terminator", "Alien");
  }

  @Test
  void findByRatingIsEmptyWhenNoMovieHasTheRating() {
    assertThat(movies.findByRating(Rating.NC17)).isEmpty();
  }
}
