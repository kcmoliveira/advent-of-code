package aoc2026.d6;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


public class Part1 extends BaseChallenge {
    private static final String DASH = "-";
    private static final String COMMA = ",";

    protected Part1(ExecutionMode executionMode) {
        super(executionMode);
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 1;
    }

    static void main() throws Exception {
        var challenge = new Part1(ExecutionMode.RESPONSE);
        challenge.run();
    }

    public void scenario() throws Exception {
        var inputFilePath = getInputFilePath();
//        IO.println(inputFilePath);

        var fullConnections = new HashMap<String, Set<String>>();
        Files.readAllLines(inputFilePath)
                .stream()
                .map(line -> line.split(DASH))
                .forEach(parts -> {
                    String origin = parts[0];
                    fullConnections.putIfAbsent(origin, new HashSet<>());

                    Arrays.stream(parts[1].split(COMMA))
                            .map(String::trim)
                            .forEach(destination -> {
                                fullConnections.putIfAbsent(destination, new HashSet<>());
                                fullConnections.get(origin).add(destination);
                                fullConnections.get(destination).add(origin);
                            });
                });
        IO.println(fullConnections);

        while (!fullConnections.isEmpty()) {
            int max = fullConnections.values().stream().mapToInt(Set::size).max().orElse(0);

            var corners = fullConnections.entrySet().stream()
                    .filter(entry -> entry.getValue().size() < max)
                    .map(Map.Entry::getKey).toList();

            if (corners.isEmpty()) {
                break;
            }

            corners.forEach(corner -> {
                var neighbors = fullConnections.remove(corner);
                neighbors.stream().filter(fullConnections::containsKey).forEach(neighbor -> {
                    fullConnections.get(neighbor).remove(corner);
                });
            });
        }

        IO.println(fullConnections.keySet());
    }
}
