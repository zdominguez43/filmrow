package com.zoedo.filmrow.movie;

public record CreateMovieRequest(
    String title,
    String description,
    String genres,
    int durationMinutes,
    String posterPath,
    String releaseDate,
    String ageRating
) {
    
}
