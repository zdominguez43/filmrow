package com.zoedo.filmrow.movie;

import java.time.LocalDate;

public record MovieResponse(
    Long movieId,
    String title,
    String description,
    String genres,
    int durationMinutes,
    String posterPath,
    LocalDate releaseDate,
    String ageRating
) {
    public static MovieResponse from(Movie movie) {
        return new MovieResponse(
            movie.getMovieId(),
            movie.getTitle(),
            movie.getDescription(),
            movie.getGenres(),
            movie.getDurationMinutes(),
            movie.getPosterPath(),
            movie.getReleaseDate(),
            movie.getAgeRating()
        );
    }
}
