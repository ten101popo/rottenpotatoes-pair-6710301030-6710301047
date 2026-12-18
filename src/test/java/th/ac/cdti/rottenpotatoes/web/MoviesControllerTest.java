package th.ac.cdti.rottenpotatoes.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.service.MovieService;

/** Slice test: only MoviesController and the MVC layer load; the service is a Mockito double. */
@WebMvcTest(MoviesController.class)
class MoviesControllerTest {

  private static final StoredMovie ALADDIN =
      new StoredMovie(1L, new Movie("Aladdin", Rating.G, "", LocalDate.of(1992, 11, 25)));

  @Autowired
  private MockMvc mvc;

  @MockitoBean
  private MovieService movies;

  @Test
  void listPageShowsTheMoviesFromTheService() throws Exception {
    given(movies.all()).willReturn(List.of(ALADDIN));

    mvc.perform(get("/movies"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/index"))
        .andExpect(model().attribute("movies", List.of(ALADDIN)))
        .andExpect(result ->
            assertThat(result.getResponse().getContentAsString()).contains("Aladdin"));
  }

  @Test
  void invalidFormComesBackWithErrorsAndNothingIsSaved() throws Exception {
    mvc.perform(post("/movies")
            .param("title", " ")
            .param("rating", "")
            .param("releaseYear", "1920"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/new"))
        .andExpect(model().attributeHasFieldErrors("movieForm", "title", "rating", "releaseYear"));

    then(movies).should(never()).add(any());
  }

  @Test
  void validFormIsSavedAndRedirectsToTheList() throws Exception {
    given(movies.add(any())).willReturn(
        new StoredMovie(4L, new Movie("Alien", Rating.R, "", LocalDate.of(1979, 1, 1))));

    mvc.perform(post("/movies")
            .param("title", "Alien")
            .param("rating", "R")
            .param("releaseYear", "1979"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies"))
        .andExpect(flash().attribute("notice", "Movie 'Alien' was added."));
  }

  @Test
  void detailPageShowsTheMovie() throws Exception {
    given(movies.get(1L)).willReturn(ALADDIN);

    mvc.perform(get("/movies/1"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/show"))
        .andExpect(model().attribute("movie", ALADDIN));
  }

  @Test
  void formPageListsEveryRating() throws Exception {
    mvc.perform(get("/movies/new"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/new"))
        .andExpect(model().attribute("ratings", Rating.values()));
  }

  @Test
  void editFormIsFilledWithTheStoredMovie() throws Exception {
    given(movies.get(1L)).willReturn(ALADDIN);

    mvc.perform(get("/movies/1/edit"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/edit"))
        .andExpect(model().attribute("movieId", 1L))
        .andExpect(result -> {
          MovieForm form = (MovieForm) result.getModelAndView().getModel().get("movieForm");
          assertThat(form.getTitle()).isEqualTo("Aladdin");
          assertThat(form.getRating()).isEqualTo(Rating.G);
          assertThat(form.getReleaseYear()).isEqualTo(1992);
        });
  }

  @Test
  void validUpdateRedirectsToTheDetailPage() throws Exception {
    given(movies.update(eq(1L), any())).willReturn(
        new StoredMovie(1L, new Movie("Aladdin (1992)", Rating.G, "", LocalDate.of(1992, 1, 1))));

    mvc.perform(post("/movies/1")
            .param("title", "Aladdin (1992)")
            .param("rating", "G")
            .param("releaseYear", "1992"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies/1"))
        .andExpect(flash().attribute("notice", "Movie 'Aladdin (1992)' was updated."));
  }

  @Test
  void invalidUpdateStaysOnTheEditPage() throws Exception {
    mvc.perform(post("/movies/1")
            .param("title", "")
            .param("rating", "G")
            .param("releaseYear", "1992"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/edit"))
        .andExpect(model().attribute("movieId", 1L))
        .andExpect(model().attributeHasFieldErrors("movieForm", "title"));

    then(movies).should(never()).update(anyLong(), any());
  }

  @Test
  void deleteRedirectsToTheListWithNotice() throws Exception {
    mvc.perform(post("/movies/2/delete"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies"))
        .andExpect(flash().attribute("notice", "Movie 2 was deleted."));

    then(movies).should().delete(2L);
  }

  @Test
  void movieWithoutRatingIsListed() throws Exception {
    StoredMovie vertigo =
        new StoredMovie(5L, new Movie("Vertigo", null, "", LocalDate.of(1958, 5, 9)));
    given(movies.all()).willReturn(List.of(vertigo));

    mvc.perform(get("/movies"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/index"))
        .andExpect(result ->
            assertThat(result.getResponse().getContentAsString()).contains("Vertigo"));
  }
}
