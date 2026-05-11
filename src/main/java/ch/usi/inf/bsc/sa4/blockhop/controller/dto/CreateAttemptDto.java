package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.jspecify.annotations.Nullable;

/// Data Transfer Object for creating an attempt.
///
/// @param startedFromCheckpoint the checkpoint index 
/// from which the attempt started, or null if from spawn
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides attempt creation data for API requests
///
public record CreateAttemptDto(@Nullable Integer startedFromCheckpoint) {}
