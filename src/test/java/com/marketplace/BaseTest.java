package com.marketplace;

import com.marketplace.util.DatabaseManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Base test class setting up an isolated temporary SQLite database for each test run.
 */
public abstract class BaseTest {

    private Path tempDbPath;

    @BeforeEach
    public void setUpDatabase() throws IOException {
        tempDbPath = Files.createTempFile("test_marketplace_", ".db");
        String formattedPath = tempDbPath.toAbsolutePath().toString().replace('\\', '/');
        DatabaseManager testDb = new DatabaseManager("jdbc:sqlite:" + formattedPath);
        DatabaseManager.setInstance(testDb);
    }

    @AfterEach
    public void tearDownDatabase() throws IOException {
        DatabaseManager.reset();
        if (tempDbPath != null) {
            try {
                Files.deleteIfExists(tempDbPath);
            } catch (Exception ignored) {}
        }
    }
}
