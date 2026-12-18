package th.ac.cdti.rottenpotatoes.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * Storage for movies. Spring Data JPA writes the implementation at startup: {@code save},
 * {@code findById}, {@code findAll} and {@code delete} come from {@link JpaRepository}. The service
 * talks to this interface and never to Hibernate directly.
 */
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

  /** Derived query: Spring Data builds the select from the method name, with a bound parameter. */
  List<MovieEntity> findByRating(Rating rating);
}
