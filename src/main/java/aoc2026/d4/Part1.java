package aoc2026.d4;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

public class Part1 extends BaseChallenge {
    public static final String ANY_COLOR_MARK = "?";

    protected Part1(ExecutionMode executionMode) {
        super(executionMode);
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 1;
    }

    static void main() throws Exception {
        var challenge = new Part1(ExecutionMode.TESTING);
        challenge.run();
    }

    public void scenario() throws Exception {
        var inputFilePath = getInputFilePath();
//        IO.println(inputFilePath);

        var result = Files.readAllLines(inputFilePath).stream().mapToInt(this::handleLine).sum();
        IO.println("Result: " + result);
    }

    private int handleLine(String line) {
        var pattern = new StringBuilder(line);
        var possiblePattern = new StringBuilder();

        line.chars()
            .mapToObj(charAt -> String.valueOf((char) charAt))
            .forEach(charAtAsString -> {
                possiblePattern.append(charAtAsString);

                Optional<String> patternValidation = validatePattern(possiblePattern.toString(), line);
                if (patternValidation.isPresent() && patternValidation.get().length() < pattern.length()) {
                    pattern.delete(0, pattern.length());
                    pattern.append(patternValidation.get());
                }
            });

        IO.println(line + ": " + pattern);

        return pattern.length();
    }

    private Optional<String> validatePattern(String possiblePattern, String line) {
        var colors = line.chars()
                .mapToObj(charAt -> String.valueOf((char) charAt))
                .filter(color -> ! ANY_COLOR_MARK.equals(color))
                .toList();

        if (line.replaceAll(Pattern.quote(ANY_COLOR_MARK), "").isEmpty()) {
            return Optional.of(String.valueOf(line.charAt(0)));
        }

        return getAcceptablePattern(possiblePattern, colors, line);
    }

    private Optional<String> getAcceptablePattern(String possiblePattern, List<String> colors, String line) {
        if (possiblePattern.contains(ANY_COLOR_MARK)) {
            return colors.stream().map(color -> getAcceptablePattern(possiblePattern.replaceFirst(Pattern.quote(ANY_COLOR_MARK), color), colors, line)).filter(Optional::isPresent).findFirst().flatMap(Function.identity());
//            return replaceMark(possiblePattern.replaceFirst(Pattern.quote(ANY_COLOR_MARK), color), color, line);
        }

        var createdSequence = new StringBuilder();
        IntStream.range(0, (line.length() / possiblePattern.length()) + 1)
                .forEach(_ -> createdSequence.append(possiblePattern));

        if (IntStream.range(0, line.length())
                .filter(index -> line.charAt(index) == createdSequence.charAt(index) || line.charAt(index) == ANY_COLOR_MARK.charAt(0))
                .count() == line.length()) {
            return Optional.of(possiblePattern);
        }

        return Optional.empty();
//        return createdSequence.indexOf(line.replace(ANY_COLOR_MARK, currentColor)) == 0;
    }
}
