package ch.usi.inf.bsc.sa4.blockhop.model;

/// Represents the type of reaction a user can have on a level.
/// A user can like, dislike or favorite a level, or have no reaction at all.
public enum ReactionType {

    /// The level is liked by the user 
    LIKE,

    /// The level is disliked by the user 
    DISLIKE, 

    /// The level is favorited by the user 
    FAVORITE,

    /// The level has no reaction by the user 
    NONE
}
