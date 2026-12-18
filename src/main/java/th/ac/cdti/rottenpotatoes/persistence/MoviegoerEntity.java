package th.ac.cdti.rottenpotatoes.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;

/**
 * A row of the {@code moviegoers} table and the owning side of the M:N {@code watchlist} join
 * table (see {@code V3__add_watchlist.sql}).
 */
@Entity
@Table(name = "moviegoers")
public class MoviegoerEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String email;

  @ManyToMany
  @JoinTable(
      name = "watchlist",
      joinColumns = @JoinColumn(name = "moviegoer_id"),
      inverseJoinColumns = @JoinColumn(name = "movie_id"))
  private Set<MovieEntity> watchlist = new LinkedHashSet<>();

  /** For JPA only. */
  protected MoviegoerEntity() {}

  /** Creates a new unsaved moviegoer row from the validated domain record. */
  public MoviegoerEntity(Moviegoer moviegoer) {
    this.name = moviegoer.name();
    this.email = moviegoer.email();
  }

  /** Adds a movie to this moviegoer's watch-list (duplicates ignored by the Set). */
  public void watch(MovieEntity movie) {
    watchlist.add(movie);
  }

  /** Read-only view of the movies in this moviegoer's watch-list. */
  public Set<MovieEntity> getWatchlist() {
    return Collections.unmodifiableSet(watchlist);
  }

  /** Converts this row back into the domain {@link Moviegoer} record. */
  public Moviegoer toDomain() {
    return new Moviegoer(name, email);
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  @Override
  public boolean equals(Object other) {
    return this == other
        || (other instanceof MoviegoerEntity that && id != null && id.equals(that.id));
  }

  @Override
  public int hashCode() {
    return MoviegoerEntity.class.hashCode();
  }
}
