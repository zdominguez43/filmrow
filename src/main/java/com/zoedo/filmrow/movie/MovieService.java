package com.zoedo.filmrow.movie;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieService {
    
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Movie getMovie(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    @Transactional
    public Movie createMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    @Transactional
    public void deleteMovie(Long id) {
        movieRepository.delete(getMovie(id));
    }

    @Transactional
    public Movie updateMovie(Long id, Movie updatedMovie) {
        Movie existingMovie = getMovie(id);
        existingMovie.updateMovie(
            updatedMovie.getTitle(),
            updatedMovie.getDescription(),
            updatedMovie.getGenres(),
            updatedMovie.getDurationMinutes(),
            updatedMovie.getPosterPath(),
            updatedMovie.getReleaseDate(),
            updatedMovie.getAgeRating()
        );
        return existingMovie;
    }
}


