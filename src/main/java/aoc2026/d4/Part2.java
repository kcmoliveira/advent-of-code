package aoc2026.d4;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Part2 extends BaseChallenge {
    public static final String ANY_COLOR_MARK = "?";

    protected Part2(ExecutionMode executionMode) {
        super(executionMode);
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 1;
    }

    static void main() throws Exception {
        var challenge = new Part2(ExecutionMode.RESPONSE);
        challenge.run();
    }

    public void scenario() throws Exception {
        var inputFilePath = getInputFilePath();
//        IO.println(inputFilePath);

        var line = String.join("", Files.readAllLines(inputFilePath));
        var result = handleLine(line);
        IO.println("Result: " + result);
    }

    private int handleLine(String line) {
        if (line.replaceAll(Pattern.quote(ANY_COLOR_MARK), "").isEmpty()) {
            return 1;
        }

        var minPatternLength = line.replaceAll(Pattern.quote(ANY_COLOR_MARK), "").chars()
                .mapToObj(charAt -> String.valueOf((char) charAt))
                .collect(Collectors.toSet());

        var possiblePattern = IntStream.range(minPatternLength.size(), line.length())
                .mapToObj(cutoff -> {
                    var possible = line.substring(0, cutoff);

                    var createdSequence = IntStream.range(0, (line.length() / possible.length()) + 1)
                            .mapToObj(_ -> possible)
                            .collect(Collectors.joining());

                    if (IntStream.range(0, line.length())
                            .filter(index -> line.charAt(index) == createdSequence.charAt(index) || line.charAt(index) == ANY_COLOR_MARK.charAt(0) || createdSequence.charAt(index) == ANY_COLOR_MARK.charAt(0))
                            .count() == line.length()) {
                        return Optional.of(possible);
                    }

                    return Optional.<String>empty();
                })
                .filter(Predicate.not(Optional::isEmpty))
                .findFirst()
                .flatMap(Function.identity());

        IO.println(line + ": " + possiblePattern);

        return possiblePattern.map(String::length).orElse(0);
    }
}
