package com.goldenraspberry.awards.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AwardIntervalResponse {
    private List<ProducerInterval> min;
    private List<ProducerInterval> max;
}
