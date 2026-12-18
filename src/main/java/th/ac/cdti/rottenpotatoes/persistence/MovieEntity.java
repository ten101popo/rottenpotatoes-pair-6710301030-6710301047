package th.ac.cdti.rottenpotatoes.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * A row of the {@code movies} table (see {@code db/migration/V1__create_movies.sql}).
 *
 * <p>This is an entity, not a record: JPA needs a no-arg constructor, mutable fields it can set
 * after loading, and an identity that lives in the database (the {@code id}). The domain
 * {@link Movie} stays a record with no id and no database concern; {@link #toDomain()} and
 * {@link #updateFrom(Movie)} translate between the two (Data Mapper).
 */
@Entity
@Table(name = "movies")
public class MovieEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  /** Null only for a movie released before 1 November 1968 (domain ReleasePolicy). */
  @Enumerated(EnumType.STRING)
  @Column(length = 10)
  private Rating rating;

  @Column(nullable = false, length = 2000)
  private String description;

  @Column(name = "release_date", nullable = false)
  private LocalDate releaseDate;

  /** Inverse side of the 1:N: {@code mappedBy} says "the foreign key is on ReviewEntity.movie". */
  @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("id")
  private List<ReviewEntity> reviews = new ArrayList<>();

  /** For JPA only: Hibernate instantiates the class and then sets the fields. */
  protected MovieEntity() {}

  /** A new, not yet saved row for this domain movie; the id arrives on save. */
  public MovieEntity(Movie movie) {
    updateFrom(movie);
  }

  /** Copies the fields of the domain record into this row; the id is untouched. */
  public void updateFrom(Movie movie) {
    this.title = movie.title();
    this.rating = movie.rating();
    this.description = movie.description();
    this.releaseDate = movie.releaseDate();
  }

  /** The domain record for this row: validated again by the record's constructor. */
  public Movie toDomain() {
    return new Movie(title, rating, description, releaseDate);
  }

  /** The domain record together with the id this row has in the database. */
  public StoredMovie toStored() {
    return new StoredMovie(id, toDomain());
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public Rating getRating() {
    return rating;
  }

  public String getDescription() {
    return description;
  }

  public LocalDate getReleaseDate() {
    return releaseDate;
  }

  /** Adds a review and sets both sides of the association in one place. */
  public void addReview(ReviewEntity review) {
    reviews.add(review);
    review.attachTo(this);
  }

  /** The reviews in id order; read-only, and only inside a transaction (lazy). */
  public List<ReviewEntity> getReviews() {
    return Collections.unmodifiableList(reviews);
  }

  /** Two rows are the same movie when they have the same database id; unsaved rows never are. */
  @Override
  public boolean equals(Object other) {
    return this == other
        || (other instanceof MovieEntity that && id != null && id.equals(that.id));
  }

  /** Constant on purpose: the id changes from null to a value on save, a hash must not. */
  @Override
  public int hashCode() {
    return MovieEntity.class.hashCode();
  }
}
