import org.gradle.tooling.GradleConnector;
import org.gradle.tooling.ProjectConnection;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class SimpleGradleLauncher {
    public static void main(String[] args) {
        if (args.length != 3) throw new IllegalArgumentException("Expected 3 arguments (Gradle project dir, Gradle user home dir, Tasks) but got " + args.length);

        Path projectDir = Objects.requireNonNull(Paths.get(args[0]));
        Path gradleUserHomeDir = Objects.requireNonNull(Paths.get(args[1]));
        String tasks = Objects.requireNonNull(args[2]);

        System.out.println("Starting Gradle build via Tooling API");
        System.out.println("Gradle project dir: " + projectDir);
        System.out.println("Gradle user home dir: " + gradleUserHomeDir);
        System.out.println("Tasks: " + tasks);

        try {
            System.out.println("--------------------------------------------------------------------------------");
            launchGradle(projectDir, gradleUserHomeDir, tasks);
            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("Gradle build finished");
        } catch (RuntimeException e) {
            System.out.println("--------------------------------------------------------------------------------");
            System.err.println("Gradle build failed");
            e.printStackTrace(System.err);
        }
    }

    private static void launchGradle(@NotNull Path projectDir, @NotNull Path gradleUserHomeDir, @NotNull String tasks) {
        try (ProjectConnection connection = GradleConnector.newConnector()
                .forProjectDirectory(projectDir.toFile())
                .useGradleUserHomeDir(gradleUserHomeDir.toFile())
                .connect()) {

            connection.newBuild()
                    .forTasks(tasks)
                    .setStandardOutput(System.out)
                    .setStandardError(System.out)
                    .run();
        }
    }
}
