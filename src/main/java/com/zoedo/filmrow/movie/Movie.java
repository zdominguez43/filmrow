package com.zoedo.filmrow.movie;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Lets postgres auto-increment the ID on insert
    private Long movieId;

    @Column(unique = true)
    private Long tmdbId;
    
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT") 
    private String description;

    @Column(length = 255)
    private String genres;

    @Column(nullable = false)
    private int durationMinutes;

    @Column(length = 255)
    private String posterPath;

    private LocalDate releaseDate;

    @Column(nullable = false, length = 10)
    private String ageRating;

    @Column(nullable = false)
    private Instant createdAt;

    protected Movie() {
        // JPA needs empty constructor to instantiate the entity 
    }

    public Movie(Long tmdbId, String title, String description, String genres, int durationMinutes, String posterPath, LocalDate releaseDate, String ageRating) {
        this.tmdbId = tmdbId;
        this.title = title;
        this.description = description;
        this.genres = genres;
        this.durationMinutes = durationMinutes;
        this.posterPath = posterPath;
        this.releaseDate = releaseDate;

        if (ageRating == null || ageRating.isBlank()) {
            this.ageRating = "UNRATED"; // Default to UNRATED if no age rating is provided
        } else {
            this.ageRating = ageRating;
        }
        
        this.createdAt = Instant.now();
    }

    public void updateMovie(String title, String description, String genres, Integer durationMinutes, String posterPath, LocalDate releaseDate, String ageRating) {
        this.title = title;
        this.description = description;
        this.genres = genres;
        this.durationMinutes = durationMinutes;
        this.posterPath = posterPath;
        this.releaseDate = releaseDate;
        this.ageRating = (ageRating == null || ageRating.isBlank()) ? "UNRATED" : ageRating;
    }

    public Long getMovieId() { return movieId; }

    public Long getTmdbId() { return tmdbId; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public String getGenres() { return genres; }

    public int getDurationMinutes() { return durationMinutes; }

    public String getPosterPath() { return posterPath; }

    public LocalDate getReleaseDate() { return releaseDate; }

    public String getAgeRating() { return ageRating; }

    public Instant getCreatedAt() { return createdAt; }

}
