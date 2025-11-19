package com.goldenraspberry.awards.infrastructure.persistence.repository;

import com.goldenraspberry.awards.infrastructure.persistence.entity.MovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieJpaRepository extends JpaRepository<MovieEntity, Long> {
    
    @Query("SELECT m FROM MovieEntity m WHERE m.winner = true")
    List<MovieEntity> findByWinnerTrue();
}
