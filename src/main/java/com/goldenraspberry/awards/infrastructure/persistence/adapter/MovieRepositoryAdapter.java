package com.goldenraspberry.awards.infrastructure.persistence.adapter;

import com.goldenraspberry.awards.domain.model.Movie;
import com.goldenraspberry.awards.domain.port.outbound.MovieRepositoryPort;
import com.goldenraspberry.awards.infrastructure.persistence.entity.MovieEntity;
import com.goldenraspberry.awards.infrastructure.persistence.repository.MovieJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MovieRepositoryAdapter implements MovieRepositoryPort {
    
    private final MovieJpaRepository jpaRepository;
    
    public MovieRepositoryAdapter(MovieJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    
    @Override
    public Movie save(Movie movie) {
        MovieEntity entity = toEntity(movie);
        MovieEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }
    
    @Override
    public List<Movie> findAllWinners() {
        return jpaRepository.findByWinnerTrue().stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Movie> findAll() {
        return jpaRepository.findAll().stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    private MovieEntity toEntity(Movie movie) {
        return MovieEntity.builder()
            .id(movie.getId())
            .year(movie.getYear())
            .title(movie.getTitle())
            .studios(movie.getStudios())
            .producers(movie.getProducers())
            .winner(movie.getWinner())
            .build();
    }
    
    private Movie toDomain(MovieEntity entity) {
        return Movie.builder()
            .id(entity.getId())
            .year(entity.getYear())
            .title(entity.getTitle())
            .studios(entity.getStudios())
            .producers(entity.getProducers())
            .winner(entity.getWinner())
            .build();
    }
}
