package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

/// Data Transfer Object representing a level's clear condition.
///
/// @param type        the string name of the condition type (e.g. "COLLECT_COINS")
/// @param targetValue the target amount required to clear the condition
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides clear condition data for API requests and responses
///
public record ClearConditionDto(
    String type,
    int targetValue
) {}
