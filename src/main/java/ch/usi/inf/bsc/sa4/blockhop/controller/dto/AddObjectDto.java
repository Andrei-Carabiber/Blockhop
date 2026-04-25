package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;

/// Data Transfer Object for adding an object to the object layer.
///
/// @param x    the x coordinate where the object is placed
/// @param y    the y coordinate where the object is placed
/// @param type the type of the object to place
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides object placement data for add operations in API requests
///
public record AddObjectDto(int x, int y, ObjectType type) { }