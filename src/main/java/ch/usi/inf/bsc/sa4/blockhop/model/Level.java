package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Collections;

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
    /// The checkpoints of the level, stored as a list of checkpoint positions.
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<CheckpointPosition> checkpoints = new ArrayList<>();


    /// The timestamp when the level was last published, or null if never published.
    @Nullable
    private LocalDateTime lastPublishedAt;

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
                 final ObjectLayer objectLayer, final ClearCondition clearCondition, final List<CheckpointPosition> checkpoints) {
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
        setCheckpoints(checkpoints);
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

    /// Returns the timestamp when the level
    /// was last published, or null if never published.
    ///
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @return the last published timestamp, 
    ///  or null if never published.
    ///
    @Nullable
    public LocalDateTime getLastPublishedAt() {
        return lastPublishedAt;
    }

    /// Returns checkpoints of the level.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @return the checkpoints.
    ///
    ///
    public List<CheckpointPosition> getCheckpoints() {
        if (checkpoints == null) {
            checkpoints = new ArrayList<>();
        }
        return Collections.unmodifiableList(checkpoints);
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
    /// @throws IllegalStateException if the level already has checkpoints
    ///
    public void setClearCondition(final ClearCondition clearCondition) {
        final List<CheckpointPosition> safeCheckpoints = getCheckpoints();
        if (clearCondition.getType() != ClearConditionType.NONE && !safeCheckpoints.isEmpty()) {
            throw new IllegalStateException("Level cannot have a ClearCondition if it has checkpoints.");
        }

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

    /// Sets the checkpoints of the level.
    ///
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects updates the checkpoints.
    /// @param checkpoints the new checkpoints of the level.
    /// @throws IllegalArgumentException if the checkpoints are more than 3
    /// @throws IllegalStateException if there is a ClearCondition.
    ///
    public void setCheckpoints(final List<CheckpointPosition> checkpoints) {
        final List<CheckpointPosition> safeCheckpoints = checkpoints != null ? checkpoints : new ArrayList<>();
        final int maxCheckpoints = 3;
        if (safeCheckpoints.size() > maxCheckpoints) {
            throw new IllegalArgumentException("Level must have at most 3 checkpoints.");
        }
        if (clearCondition.getType() != ClearConditionType.NONE && !safeCheckpoints.isEmpty()) {
            throw new IllegalStateException("Level cannot have checkpoints if it has a ClearCondition.");
        }

        this.needsRecompletionBeforePublish = true;

        final List<CheckpointPosition> checkpointsCopy = new ArrayList<>(safeCheckpoints.size());
        for (final CheckpointPosition checkpoint : safeCheckpoints) {
            checkpointsCopy.add(new CheckpointPosition(checkpoint));
        }
        this.checkpoints = checkpointsCopy;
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


    /// Returns whether the level can be published.
    /// A level is publishable if it is not already published, does not need
    /// recompletion, has a thumbnail, and the level has been completed 
    /// by passing through all checkpoints.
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

    /// Checks wheter the level can be published.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @return true if the level is publishable, false otherwise.
    ///
    public boolean canPublish(final Collection<Attempt> attempts) {
        final boolean spawnComplete = attempts.stream()
                .filter(Attempt::isCompleted)
                .anyMatch(a -> a.getStartedFromCheckpoint() == null);

        // Completion from checkpoints
        boolean cpsComplete = true;
        final List<CheckpointPosition> safeCheckpoints = getCheckpoints();

        for (int i = 0; i < safeCheckpoints.size(); i++) {
            final int checkpointIndex = i;
            final boolean cpComplete = attempts.stream()
                    .filter(Attempt::isCompleted)
                    .anyMatch(a -> a.getStartedFromCheckpoint() != null && a.getStartedFromCheckpoint().equals(checkpointIndex));

            if (!cpComplete) {
                cpsComplete = false;
                break;
            }
        }

        return spawnComplete && cpsComplete && isPublishable();
    }


    /// publish the level
    public void publish() {
        this.published = true;
        this.lastPublishedAt = LocalDateTime.now(ZoneOffset.UTC);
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
                ", checkpoints=" + checkpoints + '}';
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
                && Objects.equals(checkpoints, other.checkpoints));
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
                lastPublishedAt, theme, checkpoints);
    }
}
