package com.goldenraspberry.awards.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    private Long id;
    private Integer year;
    private String title;
    private String studios;
    private String producers;
    private Boolean winner;
}
