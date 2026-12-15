package com.zoedo.filmrow.movie;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getMovie_ShouldThrowException_WhenMovieNotFound() {
        Long movieId = 84L;
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovie(movieId));
    }

    @Test
    void createMovie_ShouldReturnSavedMovie() {
        Movie movie = new Movie(null, "Inception", null, null, 148, null, null, "PG-13");
        when(movieRepository.save(movie)).thenReturn(movie);

        Movie savedMovie = movieService.createMovie(movie);

        assertEquals("Inception", savedMovie.getTitle());
        verify(movieRepository).save(movie);
    }

    @Test
    void getMovie_ShouldReturnMovie_WhenMovieExists() {
        Long movieId = 24L;
        Movie movie = new Movie(null, "Inception", null, null, 148, null, null, "PG-13");
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        Movie foundMovie = movieService.getMovie(movieId);

        assertEquals("Inception", foundMovie.getTitle());
        verify(movieRepository).findById(movieId);
    }

    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        Movie movie1 = new Movie(null, "Inception", null, null, 148, null, null, "PG-13");
        Movie movie2 = new Movie(null , "Whiplash", null, null, 136, null, null, "R");
        
        when(movieRepository.findAll()).thenReturn(List.of(movie1, movie2));

        assertEquals(2, movieService.getAllMovies().size());
        verify(movieRepository).findAll();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\n", "\t"})
    void createMovie_ShouldThrowException_WhenTitleIsNullOrBlank(String title) {
        Movie movie = new Movie(null, title, null, null, 148, null, null, "PG-13");

        IllegalArgumentException exception =assertThrows(IllegalArgumentException.class, () -> movieService.createMovie(movie));

        assertEquals("Movie title cannot be null or blank", exception.getMessage());

        verify(movieRepository, never()).save(movie);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void createMovie_ShouldThrowException_WhenDurationIsZeroOrNegative(Integer duration) {
        Movie movie = new Movie(null, "Inception", null, null, duration, null, null, "PG-13");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> movieService.createMovie(movie));

        assertEquals("Movie duration must be greater than zero", exception.getMessage());

        verify(movieRepository, never()).save(movie);
    }
}
