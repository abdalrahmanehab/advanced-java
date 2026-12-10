package com.pioneers.jpa.reference;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

@Service
public class FeedbackStorage {

    private static final int MAX_FILENAME_BYTES = 255;
    private static final Pattern INVALID_FILENAME_CHARS = Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]");
    private static final Pattern RESERVED_FILENAME =
            Pattern.compile("(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³]) *(?:\\..*)?");

    private final Path tempDirectory;
    private final Path feedbackDirectory;

    public FeedbackStorage(@Value("${feedback.storage.root:.}") String storageRoot) throws IOException {
        final Path root = Path.of(storageRoot).toAbsolutePath().normalize();
        this.tempDirectory = Files.createDirectories(root.resolve("temp"));
        this.feedbackDirectory = Files.createDirectories(root.resolve("feedback"));
    }

    public Resource read(final String filename) {
        if (!filename.endsWith(".txt") || !isValidFilename(filename)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        final Path file = feedbackDirectory.resolve(filename);

        if (!Files.isRegularFile(file, NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new PathResource(file);
    }

    // Serialize requests that could write to the same temporary filename.
    public synchronized boolean save(final String title, final String text) throws IOException {
        final String filename = toFilename(title);
        final Path tempFile = tempDirectory.resolve(filename);
        final Path feedbackFile = feedbackDirectory.resolve(filename);
        final Path draft = Files.createTempFile(tempDirectory, ".draft-", ".txt");

        try {
            Files.writeString(draft, text, UTF_8);
            Files.move(draft, tempFile, REPLACE_EXISTING, ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(draft);
        }

        if (Files.exists(feedbackFile, NOFOLLOW_LINKS)) {
            return false;
        }

        // Stage the copy on the feedback filesystem, which can be a separate mount from temp.
        final Path pendingFile = Files.createTempFile(feedbackDirectory, ".pending-", ".tmp");

        try {
            Files.copy(tempFile, pendingFile, REPLACE_EXISTING);
            Files.move(pendingFile, feedbackFile);
        } catch (FileAlreadyExistsException ex) {
            return false;
        } finally {
            Files.deleteIfExists(pendingFile);
        }

        Files.delete(tempFile);

        return true;
    }

    private static String toFilename(final String title) {
        final String filename = title.toLowerCase(Locale.ROOT) + ".txt";
        if (title.isBlank() || !isValidFilename(filename)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title must be a valid file name");
        }
        return filename;
    }

    private static boolean isValidFilename(final String filename) {
        return !filename.startsWith(".")
                && !INVALID_FILENAME_CHARS.matcher(filename).find()
                && !RESERVED_FILENAME.matcher(filename.toLowerCase(Locale.ROOT)).matches()
                && filename.getBytes(UTF_8).length <= MAX_FILENAME_BYTES;
    }
}
