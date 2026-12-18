package th.ac.cdti.rottenpotatoes.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A row of the {@code reviews} table (see {@code V2__add_reviews.sql}): 1 to 5 potatoes and a
 * comment for one movie. This is the owning side of the association: the {@code movie_id} foreign
 * key is here, so Hibernate writes the link from this entity.
 */
@Entity
@Table(name = "reviews")
public class ReviewEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "movie_id", nullable = false)
  private MovieEntity movie;

  @Column(nullable = false)
  private int potatoes;

  @Column(nullable = false, length = 2000)
  private String comment;

  /** For JPA only. */
  protected ReviewEntity() {}

  /** A review not yet attached to a movie; {@link MovieEntity#addReview} attaches it. */
  public ReviewEntity(int potatoes, String comment) {
    if (potatoes < 1 || potatoes > 5) {
      throw new IllegalArgumentException("potatoes must be between 1 and 5");
    }
    this.potatoes = potatoes;
    this.comment = comment == null ? "" : comment;
  }

  /** Package-private: only the movie's {@code addReview} sets the owning side. */
  void attachTo(MovieEntity movie) {
    this.movie = movie;
  }

  public Long getId() {
    return id;
  }

  public MovieEntity getMovie() {
    return movie;
  }

  public int getPotatoes() {
    return potatoes;
  }

  public String getComment() {
    return comment;
  }

  @Override
  public boolean equals(Object other) {
    return this == other
        || (other instanceof ReviewEntity that && id != null && id.equals(that.id));
  }

  @Override
  public int hashCode() {
    return ReviewEntity.class.hashCode();
  }
}
