package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;


public final class CommonMethods {

    private CommonMethods() {}

    private static WebDriver driver;

    public static void setDriver(WebDriver d) { driver = d; }

    public static WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("WebDriver is null. Initialize it in Hooks before using it.");
        }
        return driver;
    }

    public static void quitDriverQuietly() {
        if (driver != null) {
            try { driver.quit(); } catch (Throwable ignored) {} finally { driver = null; }
        }
    }

    // ---------------- Waits ----------------
    private static final Duration SHORT  = Duration.ofSeconds(5);
    private static final Duration MEDIUM = Duration.ofSeconds(12);
    private static final Duration LONG   = Duration.ofSeconds(25);

    public static WebDriverWait waitShort()  { return new WebDriverWait(getDriver(), SHORT); }
    public static WebDriverWait waitMedium() { return new WebDriverWait(getDriver(), MEDIUM); }
    public static WebDriverWait waitLong()   { return new WebDriverWait(getDriver(), LONG); }


    public static void openHtmlFromProject(String relativeOrFileName) {
        try {
            Path hit = locateHtml(relativeOrFileName).orElseThrow(() ->
                    new IllegalArgumentException(buildNotFoundMessage(relativeOrFileName))
            );
            URI uri = hit.toAbsolutePath().normalize().toUri(); // file:///… (spaces auto-escaped)
            getDriver().get(uri.toString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to open local HTML: " + relativeOrFileName, e);
        }
    }

    private static Optional<Path> locateHtml(String ask) {
        Path askedPath = Paths.get(ask).normalize();
        String askedFile = askedPath.getFileName().toString();

        Path project = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path parent  = project.getParent() != null ? project.getParent().toAbsolutePath().normalize() : null;


        if (Files.exists(askedPath)) return Optional.of(askedPath.toAbsolutePath());
        Path p1 = project.resolve(askedPath);
        if (Files.exists(p1)) return Optional.of(p1);
        if (parent != null) {
            Path p2 = parent.resolve(askedPath);
            if (Files.exists(p2)) return Optional.of(p2);
        }

        Optional<Path> found = searchDown(project, askedPath, askedFile, 6);
        if (!found.isPresent() && parent != null) {
            found = searchDown(parent, askedPath, askedFile, 6);
        }
        return found;
    }

    private static Optional<Path> searchDown(Path root, Path askedPath, String askedFile, int depth) {
        try (Stream<Path> s = Files.walk(root, depth)) {
            return s.filter(Files::isRegularFile)
                    .filter(p -> {
                        // (1) exact suffix match (e.g., ends with "src/XPath_Nodes_v1.0.html")
                        Path abs = p.toAbsolutePath().normalize();
                        Path suffix = endOf(abs, askedPath.getNameCount());
                        if (suffix != null && suffix.equals(askedPath)) return true;
                        // (2) just filename match
                        return Objects.equals(abs.getFileName().toString(), askedFile);
                    })
                    .findFirst();
        } catch (IOException ignored) {
            return Optional.empty();
        }
    }

    /** Return the last N name elements of a path (or null if too short). */
    private static Path endOf(Path path, int lastNames) {
        int nameCount = path.getNameCount();
        if (nameCount < lastNames) return null;
        return path.subpath(nameCount - lastNames, nameCount).normalize();
    }

    private static String buildNotFoundMessage(String asked) {
        Path project = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path parent  = project.getParent() != null ? project.getParent().toAbsolutePath().normalize() : null;

        StringBuilder sb = new StringBuilder();
        sb.append("File not found at relative path: ").append(asked).append('\n');
        sb.append("Looked under (recursively, depth=6):\n  ").append(project);
        if (parent != null) sb.append("\n  ").append(parent);
        sb.append("\nTip: You can also call with just the filename (e.g., \"XPath_Nodes_v1.0.html\").");
        return sb.toString();
    }

    // ---------------- Misc ----------------
    public static void pause(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }
}
