package com.goldenraspberry.awards.domain.port.outbound;

import com.goldenraspberry.awards.domain.model.Movie;

import java.util.List;

public interface MovieRepositoryPort {
    Movie save(Movie movie);
    
    List<Movie> findAllWinners();
    
    List<Movie> findAll();
}
