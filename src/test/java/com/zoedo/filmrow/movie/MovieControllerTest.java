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
    void getMovie_whenMissing_returns404() throws Exception {
        Long movieId = 99L;
        when(movieService.getMovie(movieId)).thenThrow(new MovieNotFoundException(movieId));

        mockMvc.perform(get("/movies/{id}", movieId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("MOVIE_NOT_FOUND"));
    }
}
