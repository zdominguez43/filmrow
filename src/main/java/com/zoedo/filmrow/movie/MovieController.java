package com.zoedo.filmrow.movie;

import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import java.net.URI;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/movies")
public class MovieController {
    
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/{id}")
    public MovieResponse getMovie(@PathVariable Long id) {
        Movie movie = movieService.getMovie(id);
        return MovieResponse.from(movie);
    }

    @GetMapping
    public List<MovieResponse> getAllMovies() {
        List<Movie> movies = movieService.getAllMovies();
        return movies.stream()
            .map(MovieResponse::from)
            .toList();
    }

    @PostMapping
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody CreateMovieRequest request) {
        Movie saved = movieService.createMovie(request.toMovie());
        URI location = URI.create("/movies/" + saved.getMovieId());
        return ResponseEntity.created(location).body(MovieResponse.from(saved));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
    }

    @PutMapping("/{id}")
    public MovieResponse updateMovie(@PathVariable Long id, @Valid @RequestBody CreateMovieRequest request) {
        return MovieResponse.from(movieService.updateMovie(id,request.toMovie()));
    }
}
