package com.zoedo.filmrow.movie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.List;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {
    
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    @Test
    void getMovie_whenExists_returns200andJson() throws Exception {
        Long movieId = 1L;
        Movie movie = new Movie(null, "Whiplash", null, null, 106, null, null, "R");
        when(movieService.getMovie(movieId)).thenReturn(movie);

        mockMvc.perform(get("/movies/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Whiplash"))
            .andExpect(jsonPath("$.durationMinutes").value(106))
            .andExpect(jsonPath("$.ageRating").value("R"));
    }

    @Test
    void getMovie_whenMissing_returns404andErrorJson() throws Exception {
        Long movieId = 99L;
        when(movieService.getMovie(movieId)).thenThrow(new MovieNotFoundException(movieId));

        mockMvc.perform(get("/movies/{id}", movieId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("MOVIE_NOT_FOUND"));
    }

    @Test
    void getAllMovies_whenExists_returns200andList() throws Exception {
        Movie movie1 = new Movie(null, "Whiplash", null, null, 106, null, null, "R");
        Movie movie2 = new Movie(null, "Inception", null, null, 148, null, null, "PG-13");
        when(movieService.getAllMovies()).thenReturn(List.of(movie1, movie2));

        mockMvc.perform(get("/movies"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].title").value("Whiplash"))
            .andExpect(jsonPath("$[1].title").value("Inception"));
    }

    @Test
    void getAllMovies_whenNoneExist_returns200andEmptyList() throws Exception {
        when(movieService.getAllMovies()).thenReturn(List.of());

        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
