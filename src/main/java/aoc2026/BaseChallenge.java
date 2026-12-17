package aoc2026;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.stream.IntStream;

public abstract class BaseChallenge {
    private final ExecutionMode executionMode;
    private int currentInputFileIndex;

    protected BaseChallenge(ExecutionMode executionMode) {
        this.executionMode = executionMode;
    }

    protected abstract int getNumberOfTestingFiles();
    protected abstract void scenario() throws Exception;

    public Path getInputFilePath() {
        Path projectRoot = Paths.get(System.getProperty("user.dir"));
        String packagePath = this.getClass().getPackageName().replace('.', '/');
        String inputFilename = String.format("%s.Input.%s%s.txt", getClass().getSimpleName(), executionMode, resolveInputFileIndex());

        return projectRoot
                .resolve("src/main/java")
                .resolve(packagePath)
                .resolve(inputFilename)
                .toAbsolutePath();
    }

    private String resolveInputFileIndex() {
        return ExecutionMode.TESTING.equals(executionMode) ? "." + currentInputFileIndex : "";
    }

    public void run() {
        int maxScenarios = ExecutionMode.RESPONSE.equals(executionMode) ? 1 : getNumberOfTestingFiles();
        IntStream.range(0, maxScenarios)
                .forEach(index -> {
                    this.currentInputFileIndex = index;
                    try {
//                        IO.println("===> " + index);
                        var start = LocalDateTime.now();
                        this.scenario();
                        IO.println("Elapsed: " + Duration.between(start, LocalDateTime.now()).toSeconds() + "s");
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }
}
