package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;

/// Level operations needed by editor services.
interface LevelEditingService {

    Level getLevelById(final String id);

    Level needsRecompletionBeforePublish(final Level level, final String userId);
}
