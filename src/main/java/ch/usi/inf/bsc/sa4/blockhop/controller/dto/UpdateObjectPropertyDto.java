package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

/// Data Transfer Object for updating a property of a placed object in the object layer.
///
/// @param newContent the new content value to set on the object
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides updated content data for object property update operations in API requests
///
public record UpdateObjectPropertyDto(
    String newContent
) {}
