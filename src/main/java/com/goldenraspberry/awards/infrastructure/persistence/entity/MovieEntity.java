package com.goldenraspberry.awards.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "\"YEAR\"", nullable = false)
    private Integer year;
    
    @Column(name = "title", nullable = false)
    private String title;
    
    @Column(name = "studios", columnDefinition = "TEXT")
    private String studios;
    
    @Column(name = "producers", columnDefinition = "TEXT")
    private String producers;
    
    @Column(name = "winner")
    private Boolean winner;
}
