package th.ac.cdti.rottenpotatoes.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * The 1:N association Movie - Review through the database, not through the Java heap:
 * {@code flush()} writes the pending SQL, {@code clear()} empties the persistence context, so the
 * {@code findById} that follows really reads the rows back.
 */
@DataJpaTest
class MovieReviewsTest {

  @Autowired
  private MovieRepository movies;

  @Autowired
  private TestEntityManager em;

  @Test
  void movieSavedWithTwoReviewsReadsBackTwo() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(5, "Still terrifying."));
    alien.addReview(new ReviewEntity(4, "Slow start, great finish."));

    Long id = movies.save(alien).getId();
    em.flush();
    em.clear();

    MovieEntity reloaded = movies.findById(id).orElseThrow();
    assertThat(reloaded.getReviews())
        .extracting(ReviewEntity::getPotatoes)
        .containsExactly(5, 4);
    assertThat(reloaded.getReviews()).allSatisfy(review ->
        assertThat(review.getMovie().getId()).isEqualTo(id));
  }

  @Test
  void deletingTheMovieDeletesItsReviews() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(5, "Still terrifying."));
    Long id = movies.save(alien).getId();
    em.flush();
    em.clear();

    movies.deleteById(id);
    em.flush();

    Long reviewsLeft = em.getEntityManager()
        .createQuery("select count(r) from ReviewEntity r", Long.class)
        .getSingleResult();
    assertThat(reviewsLeft).isZero();
  }
}
