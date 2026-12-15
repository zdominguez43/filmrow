package com.zoedo.filmrow.movie;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.stream.Collectors;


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
}
