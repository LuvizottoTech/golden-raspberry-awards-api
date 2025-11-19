package com.goldenraspberry.awards.application.service;

import com.goldenraspberry.awards.domain.model.AwardIntervalResponse;
import com.goldenraspberry.awards.domain.model.Movie;
import com.goldenraspberry.awards.domain.model.ProducerInterval;
import com.goldenraspberry.awards.domain.port.inbound.GetProducerIntervalsUseCase;
import com.goldenraspberry.awards.domain.port.outbound.MovieRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProducerIntervalService implements GetProducerIntervalsUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ProducerIntervalService.class);
    private final MovieRepositoryPort movieRepository;

    public ProducerIntervalService(MovieRepositoryPort movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public AwardIntervalResponse getProducerIntervals() {
        List<Movie> winningMovies = movieRepository.findAllWinners();
        
        logger.info("Found {} winning movies", winningMovies.size());
        
        Map<String, List<Integer>> producerWins = new HashMap<>();
        
        for (Movie movie : winningMovies) {
            if (movie.getProducers() != null && !movie.getProducers().isEmpty()) {
                String[] producers = movie.getProducers()
                    .replaceAll(" and ", ", ")
                    .split(",");
                
                for (String producer : producers) {
                    String cleanProducer = producer.trim();
                    if (!cleanProducer.isEmpty()) {
                        producerWins.computeIfAbsent(cleanProducer, k -> new ArrayList<>())
                            .add(movie.getYear());
                    }
                }
            }
        }
        
        List<ProducerInterval> allIntervals = new ArrayList<>();
        
        for (Map.Entry<String, List<Integer>> entry : producerWins.entrySet()) {
            String producer = entry.getKey();
            List<Integer> years = entry.getValue();
            
            Collections.sort(years);
            
            if (years.size() >= 2) {
                for (int i = 0; i < years.size() - 1; i++) {
                    int interval = years.get(i + 1) - years.get(i);
                    allIntervals.add(ProducerInterval.builder()
                        .producer(producer)
                        .interval(interval)
                        .previousWin(years.get(i))
                        .followingWin(years.get(i + 1))
                        .build());
                }
            }
        }
        
        logger.info("Processed {} producers with multiple wins", producerWins.size());
        logger.info("Total intervals calculated: {}", allIntervals.size());
        
        if (allIntervals.isEmpty()) {
            return AwardIntervalResponse.builder()
                .min(new ArrayList<>())
                .max(new ArrayList<>())
                .build();
        }
        
        int minInterval = allIntervals.stream()
            .mapToInt(ProducerInterval::getInterval)
            .min()
            .orElse(0);
        
        int maxInterval = allIntervals.stream()
            .mapToInt(ProducerInterval::getInterval)
            .max()
            .orElse(0);
        
        List<ProducerInterval> minIntervals = allIntervals.stream()
            .filter(pi -> pi.getInterval() == minInterval)
            .collect(Collectors.toList());
        
        List<ProducerInterval> maxIntervals = allIntervals.stream()
            .filter(pi -> pi.getInterval() == maxInterval)
            .collect(Collectors.toList());
        
        return AwardIntervalResponse.builder()
            .min(minIntervals)
            .max(maxIntervals)
            .build();
    }
}
