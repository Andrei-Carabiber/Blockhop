package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;

/// Data Transfer Object for completing an in-progress attempt.
///
/// @param levelId        the ID of the level being completed
/// @param endedAt        the time the attempt ended
/// @param reachedEndGate whether the player reached the end gate
/// @param coinsCollected the total number of coins collected during the attempt
/// @param snailsKilled   the total number of snails killed during the attempt
/// @param slimesKilled   the total number of slimes killed during the attempt
/// @param boxesBroken    the total number of boxes broken during the attempt
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides completion data for API requests
///
public record CompleteAttemptDto(
        String levelId,
        LocalDateTime endedAt,
        boolean reachedEndGate,
        int coinsCollected,
        int snailsKilled,
        int slimesKilled,
        int boxesBroken
) {}