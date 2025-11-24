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
        
        // Processamento único: mapeia produtores para seus anos de vitória e calcula intervalos
        Map<String, List<Integer>> producerWins = new HashMap<>();
        
        // Loop 1: Coleta de dados (único loop sobre filmes)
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
        
        // Loop 2: Cálculo de intervalos em uma única passagem
        List<ProducerInterval> minIntervals = new ArrayList<>();
        List<ProducerInterval> maxIntervals = new ArrayList<>();
        int minInterval = Integer.MAX_VALUE;
        int maxInterval = Integer.MIN_VALUE;
        
        for (Map.Entry<String, List<Integer>> entry : producerWins.entrySet()) {
            String producer = entry.getKey();
            List<Integer> years = entry.getValue();
            
            if (years.size() < 2) {
                continue;
            }
            
            Collections.sort(years);
            
            for (int i = 0; i < years.size() - 1; i++) {
                int interval = years.get(i + 1) - years.get(i);
                ProducerInterval producerInterval = ProducerInterval.builder()
                    .producer(producer)
                    .interval(interval)
                    .previousWin(years.get(i))
                    .followingWin(years.get(i + 1))
                    .build();
                
                // Atualiza mínimo
                if (interval < minInterval) {
                    minInterval = interval;
                    minIntervals.clear();
                    minIntervals.add(producerInterval);
                } else if (interval == minInterval) {
                    minIntervals.add(producerInterval);
                }
                
                // Atualiza máximo
                if (interval > maxInterval) {
                    maxInterval = interval;
                    maxIntervals.clear();
                    maxIntervals.add(producerInterval);
                } else if (interval == maxInterval) {
                    maxIntervals.add(producerInterval);
                }
            }
        }
        
        logger.info("Processed {} producers with multiple wins", producerWins.size());
        logger.info("Min interval: {}, Max interval: {}", minInterval, maxInterval);
        
        return AwardIntervalResponse.builder()
            .min(minIntervals)
            .max(maxIntervals)
            .build();
    }
}
