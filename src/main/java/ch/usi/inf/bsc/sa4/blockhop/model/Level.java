package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

///
/// @author Carabiber
///
/// Represents a game level with its layers, settings and metadata.
@Document("levels")
public final class Level {

    /// The unique identifier of the level.
    @Id
    @MongoId(FieldType.STRING)

    private @Nullable String id;
    /// The switch ID of the creator of the level.
    private final String creatorSwitchId;
    /// The title of the level.
    private String title;
    /// The description of the level.
    private String description;
    /// The world layer of the level containing the tile map.
    private WorldLayer worldLayer;
    /// The object layer of the level containing placed objects.
    private ObjectLayer objectLayer;
    /// The clear condition of the level.
    private ClearCondition clearCondition;
    /// Whether the level is published and visible to all players.
    private boolean published;
    /// The URL of the level thumbnail image.
    private String thumbnailUrl;
    /// The Cloudinary public ID of the level thumbnail image.
    private String thumbnailPublicId;
    /// Whether the creator must complete the level again before it can be published.
    private boolean needsRecompletionBeforePublish;
    /// The visual theme of the level, stored as a string for forward compatibility.
    private String theme;
    /// The likes of the level, stored as an array of user IDs.
    private ArrayList<String> likes;
    /// The dislikes of the level, stored as an array of user IDs.
    private ArrayList<String> dislikes;
    /// The favorites of the level, stored as an array of user IDs.
    private ArrayList<String> favorites;

    /// The timestamp when the level was last published, or null if never published.
    @Nullable
    private LocalDateTime lastPublishedAt;


    /// Returns the id of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the level id
    /// @return the level id
    ///
    @SuppressWarnings("NullAway")
    public String getId() {
        return id;
    }

    /// Verifies a title so that it is not blank.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the title if valid
    /// @param title the title to validate
    /// @return the same title if valid
    /// @throws IllegalArgumentException if title is blank
    ///
    public static String validateName(final String title) {
        if (title.isBlank()) {
            throw new IllegalArgumentException("String cannot be empty");
        }
        return title;
    }

    /// Creates a new Level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new unpublished level with the given parameters
    /// @param title           the title of the level
    /// @param creatorSwitchId the id of the creator switch of the level
    /// @param description     the description of the level
    /// @param worldLayer      the world layer of the level
    /// @param objectLayer     the object layer of the level
    /// @param clearCondition  the clear condition of the level
    /// @throws IllegalArgumentException if title is blank
    ///
    public Level(final String title, final String creatorSwitchId, final String description, final WorldLayer worldLayer,
                 final ObjectLayer objectLayer, final ClearCondition clearCondition) {
        this.title = validateName(title);
        this.creatorSwitchId = creatorSwitchId;
        this.description = description;
        this.worldLayer = new WorldLayer(worldLayer);
        this.objectLayer = new ObjectLayer(objectLayer);
        this.clearCondition = new ClearCondition(clearCondition);
        this.thumbnailUrl = "";
        this.thumbnailPublicId = "";
        this.published = false;
        this.needsRecompletionBeforePublish = true;
        this.theme = LevelTheme.GROUND.name();
        this.likes = new ArrayList<>();
        this.dislikes = new ArrayList<>();
        this.favorites = new ArrayList<>();
    }

    /// Returns the title of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the level title
    /// @return the level title
    ///
    public String getTitle() {
        return title;
    }

    /// Returns whether the creator must complete the level again before
    /// it can be published.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if recompletion is needed, false otherwise
    /// @return true if recompletion is needed, false otherwise
    ///
    public boolean needsRecompletionBeforePublish() {
        return needsRecompletionBeforePublish;
    }

    /// Returns a defensive copy of the world layer of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a copy of the world layer
    /// @return the world layer
    ///
    public WorldLayer getWorldLayer() {
        return new WorldLayer(this.worldLayer);
    }

    /// Returns a defensive copy of the object layer of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a copy of the object layer
    /// @return the object layer
    ///
    public ObjectLayer getObjectLayer() {
        return new ObjectLayer(this.objectLayer);
    }

    /// Returns a defensive copy of the clear condition of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a copy of the clear condition
    /// @return the clear condition
    ///
    public ClearCondition getClearCondition() {
        return new ClearCondition(this.clearCondition);
    }

    /// Returns the creator switch id of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the creator switch id
    /// @return the creator switch id
    ///
    public String getCreatorSwitchId() {
        return creatorSwitchId;
    }

    /// Returns the description of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the level description
    /// @return the level description
    ///
    public String getDescription() {
        return description;
    }

    /// Returns the thumbnail URL of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the thumbnail URL
    /// @return the thumbnail URL
    ///
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    /// Returns the thumbnail public ID of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the thumbnail public ID
    /// @return the thumbnail public ID
    ///
    public String getThumbnailPublicId() {
        return thumbnailPublicId;
    }

    /// Returns the last published timestamp of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the last published timestamp, or null if never
    ///              published
    /// @return the last published timestamp, or null
    ///
    @Nullable
    public LocalDateTime getLastPublishedAt() {
        return lastPublishedAt;
    }

    /// Sets the title of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the title if valid
    /// @param title the new title of the level
    /// @throws IllegalArgumentException if title is blank
    ///
    public void setTitle( final String title) {
        this.title = validateName(title);
    }

    /// Sets the description of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the description
    /// @param description the new description of the level
    ///
    public void setDescription(final String description) {
        this.description = description;
    }

    /// Returns whether the level is published.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the published status
    /// @return true if published, false otherwise
    ///
    public boolean isPublished() {
        return published;
    }

    /// Sets the world layer of the level and marks it as needing recompletion.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the world layer and sets
    ///              needsRecompletionBeforePublish to true
    /// @param worldLayer the new worldLayer object
    ///
    public void setWorldLayer(final WorldLayer worldLayer) {
        this.worldLayer = new WorldLayer(worldLayer);
        this.needsRecompletionBeforePublish = true;
    }

    /// Sets the clear condition of the level and marks it as needing
    /// recompletion.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the clear condition and sets
    ///              needsRecompletionBeforePublish to true
    /// @param clearCondition the new clear condition of the level
    ///
    public void setClearCondition(final ClearCondition clearCondition) {
        this.clearCondition = new ClearCondition(clearCondition);
        this.needsRecompletionBeforePublish = true;
    }

    /// Sets the object layer of the level and marks it as needing recompletion.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the object layer and sets
    ///              needsRecompletionBeforePublish to true
    /// @param objectLayer the new objectLayer object
    ///
    public void setObjectLayer(final ObjectLayer objectLayer) {
        this.objectLayer = new ObjectLayer(objectLayer);
        this.needsRecompletionBeforePublish = true;
    }

    /// Sets the thumbnail URL of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the thumbnail URL
    /// @param thumbnailUrl the new thumbnail URL of the level
    ///
    public void setThumbnailUrl(final String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    /// Sets the thumbnail public ID of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the thumbnail public ID
    /// @param thumbnailPublicId the new thumbnail public ID of the level
    ///
    public void setThumbnailPublicId(final String thumbnailPublicId) {
        this.thumbnailPublicId = thumbnailPublicId;
    }

    /// Sets the published status of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the published flag
    /// @param published true to publish, false to unpublish
    ///
    public void setPublished(final boolean published) {
        this.published = published;
    }

    /// Sets whether the level needs to be recompleted before publishing.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the needsRecompletionBeforePublish flag
    /// @param needsRecomplete true if recompletion is needed, false otherwise
    ///
    public void setNeedsRecompletionBeforePublish(final boolean needsRecomplete) {
        this.needsRecompletionBeforePublish = needsRecomplete;
    }

    /// Sets the last published timestamp of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the last published timestamp
    /// @param lastPublishedAt the new last published timestamp
    ///
    public void setLastPublishedAt(@Nullable final LocalDateTime lastPublishedAt) {
        this.lastPublishedAt = lastPublishedAt;
    }

    /// Returns the theme of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the level theme
    /// @return the level theme
    ///
    public String getTheme() {
        return theme;
    }

    /// Sets the theme of the level and marks it as needing recompletion.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the theme and sets
    ///              needsRecompletionBeforePublish to true
    /// @param theme the new theme of the level
    ///
    public void setTheme(final String theme) {
        this.theme = theme;
        this.needsRecompletionBeforePublish = true;
    }

    /// Returns the list of user IDs who liked the level.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the likes list
    /// @return the likes list
    /// 
    public List<String> getLikes() {
        return likes;
    }

    /// Add the user ID who liked the level to the likes list.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the likes list
    /// @param userId the user ID who liked the level
    ///
    public void addLike(final String userId) {
        likes.add(userId);
    }
    
    /// Returns the list of user IDs who disliked the level.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the dislikes list
    /// @return the dislikes list
    /// 
    public List<String> getDislikes() {
        return dislikes;
    }

    /// Add the user ID who disliked the level to the dislikes list.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the dislikes list
    /// @param userId the user ID who disliked the level
    ///
    public void addDislike(final String userId) {
        dislikes.add(userId);
    }

    /// Returns the list of user IDs who favored the level.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the favorites list
    /// @return the favorites list
    /// 
    public List<String> getFavorites() {
        return favorites;
    }

    /// Add the user ID who favorited the level to the favorites list.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the favorites list
    /// @param userId the user ID who liked the level
    ///
    public void addFavorite(final String userId) {
        favorites.add(userId);
    }

    /// Returns whether the level can be published.
    /// A level is publishable if it is not already published, does not need
    /// recompletion, and has a thumbnail.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the level is publishable, false otherwise
    /// @return true if the level is publishable, false otherwise
    ///
    public boolean isPublishable() {
        return !published && !needsRecompletionBeforePublish
                && !thumbnailUrl.isEmpty() && !thumbnailPublicId.isEmpty();
    }

    /// Returns a string representation of the level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a string containing the level's key fields
    /// @return a string with the level title, layers, and clear condition
    ///
    @Override
    public String toString() {
        return "Level{" + "id=" + id +
                ", title=" + title +
                ", creatorSwitchId=" + creatorSwitchId +
                ", description=" + description +
                ", worldLayer=" + worldLayer +
                ", objectLayer=" + objectLayer +
                ", clearCondition=" + clearCondition +
                ", published=" + published +
                ", needsRecompletionBeforePublish=" + needsRecompletionBeforePublish +
                ", theme=" + theme +
                ", likes=" + likes +
                ", dislikes=" + dislikes +
                ", favorites=" + favorites +'}';

    }

    /// Compares this Level with another object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the objects are equal, false otherwise
    /// @param o the object to compare with this level
    /// @return true if the objects are equal, false otherwise
    ///
    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof Level other
                && Objects.equals(id, other.id)
                && Objects.equals(title, other.title)
                && Objects.equals(worldLayer, other.worldLayer)
                && Objects.equals(objectLayer, other.objectLayer)
                && Objects.equals(clearCondition, other.clearCondition)
                && published == other.published
                && Objects.equals(description, other.description)
                && Objects.equals(creatorSwitchId, other.creatorSwitchId)
                && needsRecompletionBeforePublish == other.needsRecompletionBeforePublish
                && Objects.equals(lastPublishedAt, other.lastPublishedAt)
                && Objects.equals(theme, other.theme)
                && Objects.equals(likes, other.likes)
                && Objects.equals(dislikes, other.dislikes)
                && Objects.equals(favorites, other.favorites));
    }

    /// Computes the hash code of this Level object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the hash code of this level
    /// @return the hash code of this level
    ///
    @Override
    public int hashCode() {
        return Objects.hash(id, title, creatorSwitchId, description, worldLayer,
                objectLayer, clearCondition, published, needsRecompletionBeforePublish,
                lastPublishedAt,theme, likes, dislikes, favorites);
    }
}
