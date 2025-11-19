package com.goldenraspberry.awards.domain.port.inbound;

import com.goldenraspberry.awards.domain.model.AwardIntervalResponse;

public interface GetProducerIntervalsUseCase {
    AwardIntervalResponse getProducerIntervals();
}
