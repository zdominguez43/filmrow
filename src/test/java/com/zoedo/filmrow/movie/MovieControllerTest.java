package com.zoedo.filmrow.movie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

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

    @Test
    void createMovie_whenRequestIsValid_returns201andJson() throws Exception {
        Movie saved = new Movie(null, "Dune", null, "Sci-Fi", 155, null, null, "PG-13");
        ReflectionTestUtils.setField(saved, "movieId", 1L);
        when(movieService.createMovie(any(Movie.class))).thenReturn(saved);

        mockMvc.perform(post("/movies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Dune\",\"genres\":\"Sci-Fi\",\"durationMinutes\":155,\"ageRating\":\"PG-13\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/movies/1"))
                .andExpect(jsonPath("$.movieId").value(1))
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.genres").value("Sci-Fi"))
                .andExpect(jsonPath("$.durationMinutes").value(155))
                .andExpect(jsonPath("$.ageRating").value("PG-13"));

        ArgumentCaptor<Movie> captor = ArgumentCaptor.forClass(Movie.class);
        verify(movieService).createMovie(captor.capture());
        assertEquals("Dune", captor.getValue().getTitle());
        assertEquals("Sci-Fi", captor.getValue().getGenres());
        assertEquals(155, captor.getValue().getDurationMinutes());
        assertEquals("PG-13", captor.getValue().getAgeRating());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"durationMinutes\":155}",
        "{\"title\":\"\",\"durationMinutes\":155}",
        "{\"title\":\"Dune\"}",
        "{\"title\":\"Dune\",\"durationMinutes\":0}",
        "{\"title\":\"Dune\",\"durationMinutes\":155,\"ageRating\":\"XYZ\"}"
    })
    void createMovie_whenRequestIsInvalid_returns400(String json) throws Exception {
        mockMvc.perform(post("/movies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        
        verify(movieService, never()).createMovie(any(Movie.class));
    }

    @Test
    void deleteMovie_whenExists_returns204() throws Exception {
        Long movieId = 1L;

        mockMvc.perform(MockMvcRequestBuilders.delete("/movies/{id}", movieId))
                .andExpect(status().isNoContent());

        verify(movieService).deleteMovie(movieId);
    }

    @Test
    void deleteMovie_whenMissing_returns404andErrorJson() throws Exception {
        Long movieId = 99L;
        doThrow(new MovieNotFoundException(movieId)).when(movieService).deleteMovie(movieId);

        mockMvc.perform(MockMvcRequestBuilders.delete("/movies/{id}", movieId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MOVIE_NOT_FOUND"));

    }

    @Test
    void updateMovie_whenRequestIsValid_returns200andJson() throws Exception {
        Long movieId = 1L;
        Movie updated = new Movie(null, "Dune Part One", null, "Sci-Fi", 155, null, null, "PG-13");
        ReflectionTestUtils.setField(updated, "movieId", movieId);
        when(movieService.updateMovie(eq(movieId), any(Movie.class))).thenReturn(updated);

        mockMvc.perform(MockMvcRequestBuilders.put("/movies/{id}", movieId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Dune Part One\",\"genres\":\"Sci-Fi\",\"durationMinutes\":155,\"ageRating\":\"PG-13\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieId").value(1))
                .andExpect(jsonPath("$.title").value("Dune Part One"))
                .andExpect(jsonPath("$.genres").value("Sci-Fi"))
                .andExpect(jsonPath("$.durationMinutes").value(155))
                .andExpect(jsonPath("$.ageRating").value("PG-13"));

        ArgumentCaptor<Movie> captor = ArgumentCaptor.forClass(Movie.class);
        verify(movieService).updateMovie(eq(movieId), captor.capture());
        assertEquals("Dune Part One", captor.getValue().getTitle());
        assertEquals("Sci-Fi", captor.getValue().getGenres());
        assertEquals(155, captor.getValue().getDurationMinutes());
        assertEquals("PG-13", captor.getValue().getAgeRating());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"durationMinutes\":155}",
        "{\"title\":\"\",\"durationMinutes\":155}",
        "{\"title\":\"Dune\"}",
        "{\"title\":\"Dune\",\"durationMinutes\":0}",
        "{\"title\":\"Dune\",\"durationMinutes\":155,\"ageRating\":\"XYZ\"}"
    })
    void updateMovie_whenRequestIsInvalid_returns400(String json) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/movies/{id}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        
        verify(movieService, never()).updateMovie(any(Long.class), any(Movie.class));
    }

    @Test
    void updateMovie_whenMissing_returns404andErrorJson() throws Exception {
        Long movieId = 99L;
        doThrow(new MovieNotFoundException(movieId)).when(movieService).updateMovie(eq(movieId), any(Movie.class));

        mockMvc.perform(MockMvcRequestBuilders.put("/movies/{id}", movieId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Dune Part One\",\"genres\":\"Sci-Fi\",\"durationMinutes\":155,\"ageRating\":\"PG-13\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MOVIE_NOT_FOUND"));
    }
}
