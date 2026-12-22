package com.zoedo.filmrow.movie;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

public record CreateMovieRequest(
    Long tmdbId,
    @NotBlank @Size(max = 255) String title,
    String description,
    @Size(max = 255) String genres,
    @NotNull @Positive Integer durationMinutes,
    @Size(max = 255) String posterPath,
    LocalDate releaseDate,
    @Pattern(regexp = "G|PG|PG-13|R|NC-17|UNRATED") String ageRating
) {
    public Movie toMovie() {
        return new Movie(
            tmdbId,
            title,
            description,
            genres,
            durationMinutes,
            posterPath,
            releaseDate,
            ageRating
        );
    }
}
