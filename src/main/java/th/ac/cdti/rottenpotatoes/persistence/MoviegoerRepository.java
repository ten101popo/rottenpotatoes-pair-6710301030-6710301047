package th.ac.cdti.rottenpotatoes.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Storage for moviegoers and their M:N watch-lists. */
public interface MoviegoerRepository extends JpaRepository<MoviegoerEntity, Long> {

  /** Finds a moviegoer by unique email address. */
  Optional<MoviegoerEntity> findByEmail(String email);
}
