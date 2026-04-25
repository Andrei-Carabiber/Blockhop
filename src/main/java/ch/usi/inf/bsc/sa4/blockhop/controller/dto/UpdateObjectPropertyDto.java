package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

/// Data Transfer Object for updating a property of a placed object.
///
/// @param newContent the new content value to set on the object
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides updated content data for update operations
///
public record UpdateObjectPropertyDto(
    String newContent
) {}
