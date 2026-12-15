package com.zoedo.filmrow.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.zoedo.filmrow.movie.MovieNotFoundException;


@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MovieNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleMovieNotFoundException(MovieNotFoundException ex) {
        ApiErrorResponse errorResponse = new ApiErrorResponse("MOVIE_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
}
