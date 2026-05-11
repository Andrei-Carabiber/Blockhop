package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSearchCriteriaDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Random;

/// Service for searching and randomly selecting published levels.
///
@Service
public class LevelSearchService {

    /// repository for operations on level
    private final LevelRepository levelRepository;

    /// random object for random pick
    private final Random random = new Random();

    /// Constructs a LevelSearchService
    ///
    /// @param levelRepository the repository for level data
    @Autowired
    public LevelSearchService(final LevelRepository levelRepository) {
        this.levelRepository = levelRepository;
    }

    /// Get all published levels filtered by the criteria
    /// @param  searchCriteria the DTO containing the criteria
    ///
    /// @spec.requires nothing
    /// @spec.effects nothing
    /// @return list of published levels, sorted by number of attempts
    public List<Level> searchLevels(final LevelSearchCriteriaDTO searchCriteria){

        final List<String> themes = searchCriteria.themeNames();
        final double minClearRate = searchCriteria.minClearRate();
        final double maxClearRate = searchCriteria.maxClearRate();
        final long minAttempts = searchCriteria.minAttempts();
        final long maxAttempts = searchCriteria.maxAttempts();
        final int maxResult = searchCriteria.maxResult();
        final String q = searchCriteria.q();

        //matches everything if q is empty
        final String regexQuery = (q == null || q.isBlank()) ? ".*" : q;
        return levelRepository.getLevelsBySearchCriteria(
                minClearRate,
                maxClearRate,
                minAttempts,
                maxAttempts,
                regexQuery,
                maxResult).stream().filter(level -> themes.contains(level.getTheme())).toList();
    }

    /// Get a random level from filtered list by criteria
    /// @param  searchCriteria the DTO containing the criteria
    ///
    /// @spec.requires nothing
    /// @spec.effects nothing
    /// @return a random Level that is playable
    /// @throws NoSuchElementException if no level could be found
    public Optional<Level> pickRandomMatch(final LevelSearchCriteriaDTO searchCriteria, final long seed){
        final List<Level> criteriaList = searchLevels(searchCriteria);

        random.setSeed(seed);

        return criteriaList.isEmpty()
                ? Optional.empty() :
                Optional.of(criteriaList.get(random.nextInt(criteriaList.size())));
    }
}