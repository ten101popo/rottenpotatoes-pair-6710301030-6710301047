package th.ac.cdti.rottenpotatoes.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.persistence.MovieEntity;
import th.ac.cdti.rottenpotatoes.persistence.MovieRepository;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;

/**
 * Use cases over the catalog. Controllers call this; it decides; the repository remembers.
 *
 * <p>Each public method is one transaction: it opens when the method starts and commits when it
 * returns, so the controller never holds a database connection while it renders a page.
 */
@Service
@Transactional
public class MovieService {

  private final MovieRepository movies;

  public MovieService(MovieRepository movies) {
    this.movies = movies;
  }

  /** Every movie, in the order they were added (by id). */
  @Transactional(readOnly = true)
  public List<StoredMovie> all() {
    return movies.findAll(Sort.by("id")).stream().map(MovieEntity::toStored).toList();
  }

  /** The movie with this id, or {@link MovieNotFoundException}. */
  @Transactional(readOnly = true)
  public StoredMovie get(long id) {
    return find(id).toStored();
  }

  /** Adds a movie and returns it with the id the database assigned. */
  public StoredMovie add(Movie movie) {
    return movies.save(new MovieEntity(movie)).toStored();
  }

  /**
   * Replaces the movie with this id, or {@link MovieNotFoundException}. No explicit save: the
   * entity is managed inside the transaction, Hibernate writes the UPDATE at commit.
   */
  public StoredMovie update(long id, Movie movie) {
    MovieEntity entity = find(id);
    entity.updateFrom(movie);
    return entity.toStored();
  }

  /** Removes the movie with this id, or {@link MovieNotFoundException}. */
  public void delete(long id) {
    movies.delete(find(id));
  }

  private MovieEntity find(long id) {
    return movies.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
  }
}
