package com.goldenraspberry.awards.infrastructure.loader;

import com.goldenraspberry.awards.domain.model.Movie;
import com.goldenraspberry.awards.domain.port.outbound.MovieRepositoryPort;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class CsvMovieDataLoader {
    
    private static final Logger logger = LoggerFactory.getLogger(CsvMovieDataLoader.class);
    private static final String CSV_FILE_PATH = "movielist.csv";
    
    private final MovieRepositoryPort movieRepository;
    
    public CsvMovieDataLoader(MovieRepositoryPort movieRepository) {
        this.movieRepository = movieRepository;
    }
    
    @PostConstruct
    public void loadData() {
        logger.info("=== STARTING CSV LOADING ===");
        logger.info("Lendo o arquivo from CSV file: {}", CSV_FILE_PATH);
        
        try {
            ClassPathResource resource = new ClassPathResource(CSV_FILE_PATH);
            logger.info("CSV Resource exists: {}", resource.exists());
            logger.info("CSV Resource path: {}", resource.getPath());
            
            CSVParser parser = new CSVParserBuilder()
                    .withSeparator(';')
                    .build();
            
            try (CSVReader csvReader = new CSVReaderBuilder(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))
                    .withCSVParser(parser)
                    .withSkipLines(1)
                    .build()) {
                
                List<String[]> records = csvReader.readAll();
                logger.info("Total records read from CSV: {}", records.size());
                
                int count = 0;
                int winnersCount = 0;
                for (String[] record : records) {
                    if (record.length >= 4) {
                        boolean isWinner = record.length > 4 && "yes".equalsIgnoreCase(record[4].trim());
                        
                        Movie movie = Movie.builder()
                            .year(Integer.parseInt(record[0].trim()))
                            .title(record[1].trim())
                            .studios(record[2].trim())
                            .producers(record[3].trim())
                            .winner(isWinner)
                            .build();
                        
                        movieRepository.save(movie);
                        count++;
                        
                        if (isWinner) {
                            winnersCount++;
                            logger.debug("Winner loaded: {} ({}) - Producer: {}", 
                                movie.getTitle(), movie.getYear(), movie.getProducers());
                        }
                    }
                }
                
                logger.info("SUCESSO loaded {} movies from CSV file ({} winners)", count, winnersCount);
                
            } catch (IOException | CsvException e) {
                logger.error("Error reading CSV file", e);
                throw new RuntimeException("Failed to load movie data from CSV", e);
            }
            
        } catch (Exception e) {
            logger.error("Error loading CSV file", e);
            throw new RuntimeException("Failed to load movie data", e);
        }
    }
}
