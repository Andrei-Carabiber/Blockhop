package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerErrorException;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

/// Service for managing level thumbnails using Cloudinary
@Service
public class ThumbnailService {

    /// Cloudinary instance
    private final Cloudinary cloudinary;

    /// Constructs the ThumbnailService with the given Cloudinary instance.
    ///
    /// @param cloudinary the Cloudinary instance
    public ThumbnailService(final Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /// Uploads a thumbnail for the given level.
    ///
    /// @param level     the level to upload thumbnail for
    /// @param thumbnail the thumbnail file
    /// @throws ServerErrorException if upload fails
    public void uploadThumbnail(final Level level, final MultipartFile thumbnail) {
        try {
            // Delete existing thumbnail if present
            if (!level.getThumbnailPublicId().isEmpty()) {
                deleteThumbnail(level.getThumbnailPublicId());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            }

            // Upload new thumbnail
            final Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    thumbnail.getBytes(),
                    ObjectUtils.emptyMap()
            );

            final String thumbnailPublicId = Objects.requireNonNull(
                    uploadResult.get("public_id"),
                    "Missing public_id from Cloudinary"
            ).toString();

            final String thumbnailUrl = Objects.requireNonNull(
                    uploadResult.get("secure_url"),
                    "Missing secure_url from Cloudinary"
            ).toString();

            level.setThumbnailUrl(thumbnailUrl);
            level.setThumbnailPublicId(thumbnailPublicId);

        } catch (IOException e) {
            throw new ServerErrorException("Failed uploading the thumbnail.", e);
        }
    }

    /// Deletes the thumbnail for the given level if it exists.
    ///
    /// @param level the level whose thumbnail to delete
    /// @throws ServerErrorException if deletion fails
    public void deleteThumbnailIfExists(final Level level) {
        if (!level.getThumbnailPublicId().isEmpty()) {
            try {
                deleteThumbnail(level.getThumbnailPublicId());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            } catch (IOException e) {
                throw new ServerErrorException("Failed to delete thumbnail.", e);
            }
        }
    }

    private void deleteThumbnail(final String publicId) throws IOException {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}