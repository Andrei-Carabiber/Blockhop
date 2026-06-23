/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSearchCriteriaDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/// Service for searching and randomly selecting published levels.
///
@Service
public class LevelSearchService {

    /// repository for operations on level
    private final LevelRepository levelRepository;

    /// First constant used to mix the caller-provided seed.
    private static final long FIRST_MIXER = 0xbf58476d1ce4e5b9L;

    /// Second constant used to mix the caller-provided seed.
    private static final long SECOND_MIXER = 0x94d049bb133111ebL;

    /// Golden-ratio increment used before mixing the caller-provided seed.
    private static final long GOLDEN_INCREMENT = 0x9e3779b97f4a7c15L;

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
    public List<Level> searchLevels(final LevelSearchCriteriaDTO searchCriteria) {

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
    /// @param  seed           seed for deterministic random selection
    ///
    /// @spec.requires nothing
    /// @spec.effects nothing
    /// @return a random Level that is playable
    /// @throws NoSuchElementException if no level could be found
    public Optional<Level> pickRandomMatch(final LevelSearchCriteriaDTO searchCriteria, final long seed) {
        final List<Level> criteriaList = searchLevels(searchCriteria);

        return criteriaList.isEmpty()
                ? Optional.empty() :
                Optional.of(criteriaList.get(seededIndex(seed, criteriaList.size())));
    }

    private static int seededIndex(final long seed, final int bound) {
        long mixed = seed + GOLDEN_INCREMENT;
        mixed = (mixed ^ (mixed >>> 30)) * FIRST_MIXER;
        mixed = (mixed ^ (mixed >>> 27)) * SECOND_MIXER;
        mixed = mixed ^ (mixed >>> 31);
        return (int) Long.remainderUnsigned(mixed, bound);
    }
}