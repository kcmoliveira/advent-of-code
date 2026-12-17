package aoc2026.d8;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Collections;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


public class Part1 extends BaseChallenge {
    private static final Pattern SEED_REGEX = Pattern.compile("Seed: (.*?)$", Pattern.MULTILINE);
    private static final Pattern START_REGEX = Pattern.compile("Password start: (.*?)$", Pattern.MULTILINE);
    private static final Pattern LENGTH_REGEX = Pattern.compile("Password length: (.*?)$", Pattern.MULTILINE);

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
        var content = Files.readString(getInputFilePath());

        var seedMatcher = SEED_REGEX.matcher(content);
        var seed = seedMatcher.find() ? seedMatcher.group(1) : "";

        var startMatcher = START_REGEX.matcher(content);
        var start = Integer.parseInt(startMatcher.find() ? startMatcher.group(1) : "");

        var lengthMatcher = LENGTH_REGEX.matcher(content);
        var length = Integer.parseInt(lengthMatcher.find() ? lengthMatcher.group(1) : "");

        IO.println(seed);
        IO.println(start);
        IO.println(length);

        var password = new StringBuilder(seed);
        IntStream.iterate(0, _ -> password.length() < start + length, i -> i + 1)
                .forEach(i -> {
                    var reversed = new StringBuilder(password.substring(i, i + i + 1)).reverse();
                    IO.println(i + ": "+ password + " " + reversed);
                    password.append(reversed);
                });

        IO.println(password.substring(start - 1, start - 1 + length));
    }
}
