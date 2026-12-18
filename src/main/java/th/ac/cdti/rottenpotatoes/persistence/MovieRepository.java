package th.ac.cdti.rottenpotatoes.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Storage for movies. Spring Data JPA writes the implementation at startup: {@code save},
 * {@code findById}, {@code findAll} and {@code delete} come from {@link JpaRepository}. The service
 * talks to this interface and never to Hibernate directly.
 */
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {
}
