package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerErrorException;

import java.util.Map;
import java.util.Objects;

/// Service for managing level thumbnails using Cloudinary
@Service
public class ThumbnailService {

    private final Cloudinary cloudinary;

    @Autowired
    public ThumbnailService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /// Uploads a thumbnail for the given level.
    ///
    /// @param level     the level to upload thumbnail for
    /// @param thumbnail the thumbnail file
    /// @throws ServerErrorException if upload fails
    public void uploadThumbnail(Level level, MultipartFile thumbnail) {
        try {
            // Delete existing thumbnail if present
            if (!level.getThumbnailPublicId().isEmpty()) {
                deleteThumbnail(level.getThumbnailPublicId());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            }

            // Upload new thumbnail
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    thumbnail.getBytes(),
                    ObjectUtils.emptyMap()
            );

            String thumbnailPublicId = Objects.requireNonNull(
                    uploadResult.get("public_id"),
                    "Missing public_id from Cloudinary"
            ).toString();

            String thumbnailUrl = Objects.requireNonNull(
                    uploadResult.get("secure_url"),
                    "Missing secure_url from Cloudinary"
            ).toString();

            level.setThumbnailUrl(thumbnailUrl);
            level.setThumbnailPublicId(thumbnailPublicId);

        } catch (Exception e) {
            throw new ServerErrorException("Failed uploading the thumbnail.", e);
        }
    }

    /// Deletes the thumbnail for the given level if it exists.
    ///
    /// @param level the level whose thumbnail to delete
    /// @throws ServerErrorException if deletion fails
    public void deleteThumbnailIfExists(Level level) {
        if (!level.getThumbnailPublicId().isEmpty()) {
            try {
                deleteThumbnail(level.getThumbnailPublicId());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            } catch (Exception e) {
                throw new ServerErrorException("Failed to delete thumbnail.", e);
            }
        }
    }

    private void deleteThumbnail(String publicId) throws Exception {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}