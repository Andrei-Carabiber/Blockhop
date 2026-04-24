package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;

/// Data Transfer Object for removing an object from the object layer.
///
/// @param x          the x coordinate of the object to remove
/// @param y          the y coordinate of the object to remove
/// @param objectType the type of the object to remove
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides object coordinate data for remove operations in API requests
///
public record RemoveObjectDto(int x, int y, ObjectType objectType) { }
