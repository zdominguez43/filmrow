package com.zoedo.filmrow.movie;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import java.util.List;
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

}
