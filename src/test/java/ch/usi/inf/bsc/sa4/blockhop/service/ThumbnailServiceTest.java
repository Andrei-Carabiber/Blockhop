package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerErrorException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

///
/// Tests for the ThumbnailService class.
///
@SpringBootTest
@DisplayName("In the ThumbnailService class")
class ThumbnailServiceTest {

    ///
    /// Public id already stored on a level before re-uploading.
    ///
    private static final String EXISTING_PUBLIC_ID = "existing_public_id";

    ///
    /// URL already stored on a level before re-uploading.
    ///
    private static final String EXISTING_URL = "https://res.cloudinary.com/demo/image/upload/old.jpg";

    ///
    /// Public id returned by Cloudinary after a successful upload.
    ///
    private static final String NEW_PUBLIC_ID = "new_public_id";

    ///
    /// Secure URL returned by Cloudinary after a successful upload.
    ///
    private static final String NEW_URL = "https://res.cloudinary.com/demo/image/upload/new.jpg";

    ///
    /// Sample thumbnail bytes used in upload tests.
    ///
    private static final byte[] THUMBNAIL_BYTES = {1, 2, 3, 4};

    ///
    /// Owner of the level.
    ///
    private static final String OWNER = "owner";

    ///
    /// The service under test.
    ///
    @Autowired
    private ThumbnailService service;

    ///
    /// Mock for the Cloudinary bean injected into the service.
    ///
    @MockitoBean
    private Cloudinary cloudinary;

    ///
    /// Mock for the Cloudinary Uploader, re-created before each test.
    ///
    private Uploader uploader;

    @BeforeEach
    void setUp() {
        uploader = Mockito.mock(Uploader.class);
        Mockito.when(cloudinary.uploader()).thenReturn(uploader);
    }

    private Level createLevel(final String publicId, final String url) {
        final Level level = new Level(
                "title",
                OWNER,
                "desc",
                new WorldLayer(),
                new ObjectLayer(),
                new ClearCondition(),
                new ArrayList<>());
        level.setThumbnailPublicId(publicId);
        level.setThumbnailUrl(url);
        return level;
    }

    private MultipartFile mockMultipartFile() throws IOException {
        final MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(file.getBytes()).thenReturn(THUMBNAIL_BYTES);
        return file;
    }

    private Map<String, Object> uploadResult(final String publicId, final String secureUrl) {
        final Map<String, Object> result = new ConcurrentHashMap<>();
        if (publicId != null) {
            result.put("public_id", publicId);
        }
        if (secureUrl != null) {
            result.put("secure_url", secureUrl);
        }
        return result;
    }

    ///
    /// Test class for uploadThumbnail.
    ///
    @Nested
    @DisplayName("uploadThumbnail")
    class UploadThumbnailTests {

        @Test
        @DisplayName("uploads a new thumbnail and updates the level when no thumbnail exists")
        void uploadsWhenNoExistingThumbnail() throws IOException {
            final Level level = createLevel("", "");
            final MultipartFile file = mockMultipartFile();

            Mockito.when(uploader.upload(Mockito.any(), Mockito.anyMap()))
                    .thenReturn(uploadResult(NEW_PUBLIC_ID, NEW_URL));

            service.uploadThumbnail(level, file);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(NEW_PUBLIC_ID, level.getThumbnailPublicId()),
                    () -> Assertions.assertEquals(NEW_URL, level.getThumbnailUrl()));
            Mockito.verify(uploader, Mockito.never()).destroy(Mockito.anyString(), Mockito.anyMap());
        }

        @Test
        @DisplayName("deletes the existing thumbnail before uploading a new one")
        void deletesExistingBeforeUpload() throws IOException {
            final Level level = createLevel(EXISTING_PUBLIC_ID, EXISTING_URL);
            final MultipartFile file = mockMultipartFile();

            Mockito.when(uploader.upload(Mockito.any(), Mockito.anyMap()))
                    .thenReturn(uploadResult(NEW_PUBLIC_ID, NEW_URL));

            service.uploadThumbnail(level, file);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(NEW_PUBLIC_ID, level.getThumbnailPublicId()),
                    () -> Assertions.assertEquals(NEW_URL, level.getThumbnailUrl()));
            Mockito.verify(uploader).destroy(Mockito.eq(EXISTING_PUBLIC_ID), Mockito.anyMap());
        }

        @Test
        @DisplayName("throws ServerErrorException when reading the multipart file fails")
        void throwsServerErrorOnFileReadFailure() throws IOException {
            final Level level = createLevel("", "");
            final MultipartFile file = Mockito.mock(MultipartFile.class);
            Mockito.when(file.getBytes()).thenThrow(new IOException("read failed"));

            Assertions.assertThrows(
                    ServerErrorException.class,
                    () -> service.uploadThumbnail(level, file));
        }

        @Test
        @DisplayName("throws ServerErrorException when Cloudinary upload throws IOException")
        void throwsServerErrorOnUploadFailure() throws IOException {
            final Level level = createLevel("", "");
            final MultipartFile file = mockMultipartFile();

            Mockito.when(uploader.upload(Mockito.any(), Mockito.anyMap()))
                    .thenThrow(new IOException("upload failed"));

            Assertions.assertThrows(
                    ServerErrorException.class,
                    () -> service.uploadThumbnail(level, file));
        }

        @Test
        @DisplayName("throws NullPointerException when Cloudinary returns no public_id")
        @SuppressWarnings("NullAway")
        void throwsWhenPublicIdMissing() throws IOException {
            final Level level = createLevel("", "");
            final MultipartFile file = mockMultipartFile();

            Mockito.when(uploader.upload(Mockito.any(), Mockito.anyMap()))
                    .thenReturn(uploadResult(null, NEW_URL));

            Assertions.assertThrows(
                    NullPointerException.class,
                    () -> service.uploadThumbnail(level, file));
        }

        @Test
        @DisplayName("throws NullPointerException when Cloudinary returns no secure_url")
        @SuppressWarnings("NullAway")
        void throwsWhenSecureUrlMissing() throws IOException {
            final Level level = createLevel("", "");
            final MultipartFile file = mockMultipartFile();

            Mockito.when(uploader.upload(Mockito.any(), Mockito.anyMap()))
                    .thenReturn(uploadResult(NEW_PUBLIC_ID, null));

            Assertions.assertThrows(
                    NullPointerException.class,
                    () -> service.uploadThumbnail(level, file));
        }
    }

}