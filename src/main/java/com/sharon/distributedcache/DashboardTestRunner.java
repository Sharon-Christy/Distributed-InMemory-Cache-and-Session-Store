package com.sharon.distributedcache;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class DashboardTestRunner {

    private static final long TIMEOUT_SECONDS = 120;

    public static synchronized TestResult runTest(String testName) {
        String mainClass;
        switch (testName.toLowerCase()) {
            case "concurrency" -> mainClass =
                    "com.sharon.distributedcache.UnifiedConcurrencyDemo";
            case "performance" -> mainClass =
                    "com.sharon.distributedcache.PerformanceBenchmark";
            case "persistence" -> mainClass =
                    "com.sharon.distributedcache.DashboardPersistenceTest";
            default -> {
                return new TestResult(false, "Unknown test requested.");
            }
        }

        Path logFile = null;
        Process process = null;
        try {
            logFile = Files.createTempFile("distributed-cache-test-", ".log");
            ProcessBuilder builder = new ProcessBuilder(
                    "cmd.exe", "/c", "mvn", "-q", "exec:java",
                    "-Dexec.mainClass=" + mainClass);
            builder.directory(Path.of(System.getProperty("user.dir")).toFile());
            builder.redirectErrorStream(true);
            builder.redirectOutput(logFile.toFile());
            process = builder.start();

            boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!completed) {
                process.destroyForcibly();
                process.waitFor(5, TimeUnit.SECONDS);
                String partial = Files.readString(logFile, StandardCharsets.UTF_8);
                return new TestResult(false,
                        partial + "\nTEST TIMED OUT after " + TIMEOUT_SECONDS + " seconds.");
            }

            String output = Files.readString(logFile, StandardCharsets.UTF_8);
            boolean success = process.exitValue() == 0
                    && !output.contains("BUILD FAILURE");
            return new TestResult(success, output);

        } catch (IOException e) {
            return new TestResult(false, "Could not start test: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (process != null) process.destroyForcibly();
            return new TestResult(false, "Test execution was interrupted.");
        } finally {
            if (logFile != null) {
                try { Files.deleteIfExists(logFile); }
                catch (IOException ignored) { }
            }
        }
    }

    public static class TestResult {
        public final boolean success;
        public final String output;

        public TestResult(boolean success, String output) {
            this.success = success;
            this.output = output;
        }
    }
}
