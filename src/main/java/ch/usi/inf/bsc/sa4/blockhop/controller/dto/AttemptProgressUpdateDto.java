package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

/// Data Transfer Object for updating the progress of an in-progress attempt.
///
/// @param progressType the type of progress event (e.g. "COIN", "SLIME", "SNAIL", "BOX")
/// @param amount       the amount to add to the progress counter
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides progress update data for API requests
///
public record AttemptProgressUpdateDto(
        String progressType,
        int amount
) {
}