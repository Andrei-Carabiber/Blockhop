package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document("levels")
public class Level {

    @Id
    @MongoId(FieldType.STRING)
    @SuppressWarnings("NullAway.Init")
    private String id;
    private String creatorSwitchId;
    private String title;
    private String description;
    private WorldLayer worldLayer;
    private ObjectLayer objectLayer;
    private ClearCondition clearCondition;
    private boolean published;
    private String thumbnailUrl;
    private String thumbnailPublicId;
    private boolean needsRecompletionBeforePublish;
    private @Nullable LocalDateTime lastPublishedAt;

    /// Creates a new Level.
    ///
    /// @param title           the title of the level
    /// @param creatorSwitchId the id of the creator switch of the level
    /// @param description     the description of the level
    /// @param worldLayer      the world layer of the level
    /// @param objectLayer     the object layer of the level
    /// @param clearCondition  the clear condition of the level
    /// @throws IllegalArgumentException if title is empty
    public Level(String title, String creatorSwitchId, String description, WorldLayer worldLayer,
            ObjectLayer objectLayer, ClearCondition clearCondition) {
        this.title = validateName(title);
        this.creatorSwitchId = creatorSwitchId; // might want to validate if not empty. To see
        this.description = description;
        this.worldLayer = new WorldLayer(worldLayer);
        this.objectLayer = new ObjectLayer(objectLayer);
        this.clearCondition = new ClearCondition(clearCondition);
        this.thumbnailUrl = "";
        this.thumbnailPublicId = "";
        this.published = false;
        this.needsRecompletionBeforePublish = true;
        this.lastPublishedAt = null;
    }

    /// Returns the id of the level.
    ///
    /// @return the level id
    @SuppressWarnings("NullAway")
    public String getId() {
        return id;
    }

    /// Verifies a title so that it is not empty
    ///
    /// @param title the title to validate
    /// @return the same title if valid
    /// @throws IllegalArgumentException if title is empty
    public static String validateName(String title) {
        if (title.isBlank())
            throw new IllegalArgumentException("String cannot be empty");
        return title;
    }

    /// Returns the title of the level.
    ///
    /// @return the level title
    public String getTitle() {
        return title;
    }

    /// Returns whether the creator must complete the level again before it can be
    /// published.
    ///
    /// @return true if recompletion is needed, false otherwise
    public boolean needsRecompletionBeforePublish() {
        return needsRecompletionBeforePublish;
    }

    /// Returns the world layer of the level.
    ///
    /// @return the world layer
    public WorldLayer getWorldLayer() {
        return new WorldLayer(this.worldLayer);
    }

    /// Returns the object layer of the level.
    ///
    /// @return the object layer
    public ObjectLayer getObjectLayer() {
        return new ObjectLayer(this.objectLayer);
    }

    /// Returns the clear condition of the level.
    ///
    /// @return the clear condition
    public ClearCondition getClearCondition() {
        return new ClearCondition(this.clearCondition);
    }

    /// Returns the creator switch id of the level.
    ///
    /// @return the creator switch id
    public String getCreatorSwitchId() {
        return creatorSwitchId;
    }

    /// Returns the description of the level.
    ///
    /// @return the level description
    public String getDescription() {
        return description;
    }

    /// Returns the thumbnail URL of the level.
    ///
    /// @return the thumbnail URL
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    /// Returns the thumbnail public ID of the level.
    ///
    /// @return the thumbnail public ID
    public String getThumbnailPublicId() {
        return thumbnailPublicId;
    }

    /// Sets the title of the level. The level must be completed again before
    /// publishing.
    ///
    /// @param title the title of the level
    public void setTitle(String title) {
        this.title = validateName(title);
    }

    /// Sets the description of the level. The level must be completed again before
    /// publishing.
    ///
    /// @param description the description of the level
    public void setDescription(String description) {
        this.description = description;
    }

    /// Returns if the level is published or not.
    ///
    /// @return published or not
    public boolean isPublished() {
        return published;
    }

    /// Sets the world layer of the level. The level must be completed again before
    /// publishing.
    ///
    /// @param worldLayer the worldLayer object
    public void setWorldLayer(WorldLayer worldLayer) {
        this.worldLayer = new WorldLayer(worldLayer);
        this.setNeedsRecompletionBeforePublish(true);
        ;
    }

    /// Sets the clear condition of the level. The level must be completed again
    /// before publishing.
    ///
    /// @param clearCondition the clear condition of the level
    public void setClearCondition(ClearCondition clearCondition) {
        this.clearCondition = new ClearCondition(clearCondition);
        this.setNeedsRecompletionBeforePublish(true);
    }

    /// Sets the object layer of the level. The level must be completed again before
    /// publishing.
    ///
    /// @param objectLayer the objectLayer object
    public void setObjectLayer(ObjectLayer objectLayer) {
        this.objectLayer = new ObjectLayer(objectLayer);
        this.setNeedsRecompletionBeforePublish(true);
    }

    /// Sets the thumbnail URL of the level.
    ///
    /// @param thumbnailUrl the thumbnail URL of the level
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    /// Sets the thumbnail public ID of the level.
    ///
    /// @param thumbnailPublicId the thumbnail URL of the level
    public void setThumbnailPublicId(String thumbnailPublicId) {
        this.thumbnailPublicId = thumbnailPublicId;
    }

    /// Sets if the level is published or not.
    ///
    /// @param published published or not
    public void setPublished(boolean published) {
        this.published = published;
    }

    /// Set if the level needs to be recompleted before being able to publish it
    public void setNeedsRecompletionBeforePublish(boolean needsRecompletionBeforePublish) {
        this.needsRecompletionBeforePublish = needsRecompletionBeforePublish;
    }

    /// Returns the timestamp of the last time this level was published.
    ///
    /// @return the last published timestamp, or null if never published
    public @Nullable LocalDateTime getLastPublishedAt() {
        return lastPublishedAt;
    }

    /// Sets the timestamp of the last time this level was published.
    ///
    /// @param lastPublishedAt the timestamp to set
    public void setLastPublishedAt(LocalDateTime lastPublishedAt) {
        this.lastPublishedAt = lastPublishedAt;
    }

    /// Returns whether the level can be published. A level is publishable if it is
    /// not already published, does not need recompletion and has a thumbnail.
    ///
    /// @return true if the level is publishable, false otherwise
    public boolean isPublishable() {
        return !published && !needsRecompletionBeforePublish && !thumbnailUrl.isEmpty() && !thumbnailPublicId.isEmpty();
    }

    /// Returns a string representation of the level.
    ///
    /// @return a string containing the level title, world layer, object layer, and
    ///         clear condition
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
                ", needsRecompletionBeforePublish=" + needsRecompletionBeforePublish + '}';
    }

    /// Compares Level with another object.
    ///
    /// @param o the object to compare with the level
    /// @return true if the objects are equal, false otherwise
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Level other))
            return false;
        return Objects.equals(id, other.id)
                && Objects.equals(title, other.title)
                && Objects.equals(worldLayer, other.worldLayer)
                && Objects.equals(objectLayer, other.objectLayer)
                && Objects.equals(clearCondition, other.clearCondition)
                && Objects.equals(published, other.published)
                && Objects.equals(description, other.description)
                && Objects.equals(creatorSwitchId, other.creatorSwitchId)
                && needsRecompletionBeforePublish == other.needsRecompletionBeforePublish;
    }

    /// Computes the hash code of this Level object.
    ///
    /// @return the hash code of this Level
    @Override
    public int hashCode() {
        return Objects.hash(id,
                title,
                creatorSwitchId,
                description,
                worldLayer,
                objectLayer,
                clearCondition,
                published,
                needsRecompletionBeforePublish);
    }

}