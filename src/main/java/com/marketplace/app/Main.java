package com.marketplace.app;

import com.marketplace.util.DataSeeder;
import com.marketplace.web.Router;
import io.javalin.Javalin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application Entry Point.
 * Supports:
 * - Web Server mode (default): starts Javalin on port 8080 serving API and vanilla frontend.
 * - Interactive CLI mode (`--cli` argument): runs console interface for viva demos.
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        // Automatically seed sample data if running for first time
        DataSeeder.seedIfEmpty();

        // Check for CLI argument
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg.trim())) {
                new CliRunner().run();
                return;
            }
        }

        // Start Javalin Web Server
        int port = DEFAULT_PORT;
        String portEnv = System.getenv("PORT");
        if (portEnv != null && !portEnv.isBlank()) {
            try {
                port = Integer.parseInt(portEnv.trim());
            } catch (NumberFormatException ignored) {}
        }

        Javalin app = Router.createApp();
        app.start(port);

        logger.info("=================================================================");
        logger.info(" Freelance Marketplace is running at http://localhost:{}", port);
        logger.info(" Theme: SDG-8 Decent Work and Economic Growth");
        logger.info(" Demo Logins:");
        logger.info("   - Client:      client_tech  /  Client123!");
        logger.info("   - Freelancer:  dev_arjun    /  DevPass123!");
        logger.info("   - Admin:       admin        /  Admin123!");
        logger.info("=================================================================");
    }
}
