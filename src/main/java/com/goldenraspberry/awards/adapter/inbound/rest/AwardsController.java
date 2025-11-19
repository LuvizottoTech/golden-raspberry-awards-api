package com.goldenraspberry.awards.adapter.inbound.rest;

import com.goldenraspberry.awards.domain.model.AwardIntervalResponse;
import com.goldenraspberry.awards.domain.port.inbound.GetProducerIntervalsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AwardsController {
    
    private final GetProducerIntervalsUseCase getProducerIntervalsUseCase;
    
    public AwardsController(GetProducerIntervalsUseCase getProducerIntervalsUseCase) {
        this.getProducerIntervalsUseCase = getProducerIntervalsUseCase;
    }
    
    @GetMapping("/producers/awards/intervals")
    public ResponseEntity<AwardIntervalResponse> getProducerAwardIntervals() {
        AwardIntervalResponse response = getProducerIntervalsUseCase.getProducerIntervals();
        return ResponseEntity.ok(response);
    }
}
