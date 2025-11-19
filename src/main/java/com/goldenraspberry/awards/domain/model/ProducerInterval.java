package com.goldenraspberry.awards.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProducerInterval {
    private String producer;
    private Integer interval;
    private Integer previousWin;
    private Integer followingWin;
}
