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
