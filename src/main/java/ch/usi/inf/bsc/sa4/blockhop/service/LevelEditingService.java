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

import ch.usi.inf.bsc.sa4.blockhop.model.Level;

/// Level operations needed by editor services.
/* default */ interface LevelEditingService {

    /// Get the full details of a specific level by its ID.
    ///
    /// @param id the level ID
    /// @return the level matching the given ID
    Level getLevelById(String id);

    /// Mark a level as needing recompletion before it can be published.
    ///
    /// @param level the level to update
    /// @param userId the user performing the edit
    /// @return the updated level
    Level needsRecompletionBeforePublish(Level level, String userId);
}
