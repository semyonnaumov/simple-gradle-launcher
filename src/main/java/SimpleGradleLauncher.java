import org.gradle.tooling.GradleConnector;
import org.gradle.tooling.ProjectConnection;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class SimpleGradleLauncher {
    public static void main(String[] args) {
        if (args.length < 3) {
            throw new IllegalArgumentException("Expected at least 3 arguments (Gradle project dir, Gradle user home dir, tasks and arguments) but got " + args.length);
        }

        Path projectDir = Objects.requireNonNull(Paths.get(args[0]));
        Path gradleUserHomeDir = Objects.requireNonNull(Paths.get(args[1]));
        List<String> tasksAndArguments = Arrays.stream(args).skip(2).collect(Collectors.toList());

        System.out.println("Starting Gradle build via Tooling API");
        System.out.println("Gradle project dir: " + projectDir);
        System.out.println("Gradle user home dir: " + gradleUserHomeDir);
        System.out.println("Tasks and arguments: " + tasksAndArguments);

        try {
            System.out.println("--------------------------------------------------------------------------------");
            launchGradle(projectDir, gradleUserHomeDir, tasksAndArguments);
            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("Gradle build finished");
        } catch (RuntimeException e) {
            System.out.println("--------------------------------------------------------------------------------");
            System.err.println("Gradle build failed");
            e.printStackTrace(System.err);
        }
    }

    private static void launchGradle(@NotNull Path projectDir, @NotNull Path gradleUserHomeDir, @NotNull List<String> tasksAndArguments) {
        try (ProjectConnection connection = GradleConnector.newConnector()
                .forProjectDirectory(projectDir.toFile())
                .useGradleUserHomeDir(gradleUserHomeDir.toFile())
                .connect()) {

            connection.newBuild()
                    .addArguments(tasksAndArguments)
                    .setStandardOutput(System.out)
                    .setStandardError(System.out)
                    .run();
        }
    }
}
