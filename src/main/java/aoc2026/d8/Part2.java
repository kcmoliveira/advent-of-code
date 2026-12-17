package aoc2026.d8;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.regex.Pattern;

public class Part2 extends BaseChallenge {
    private static final Pattern SEED_REGEX = Pattern.compile("Seed: (.*?)$", Pattern.MULTILINE);
    private static final Pattern START_REGEX = Pattern.compile("Password start: (.*?)$", Pattern.MULTILINE);
    private static final Pattern LENGTH_REGEX = Pattern.compile("Password length: (.*?)$", Pattern.MULTILINE);

    private static final long OFFSET = 100_000_000_000_000L;
//    private static final long OFFSET = 0;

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
        var content = Files.readString(getInputFilePath());

        var seedMatcher = SEED_REGEX.matcher(content);
        var seed = seedMatcher.find() ? seedMatcher.group(1) : "";

        var startMatcher = START_REGEX.matcher(content);
        var start = OFFSET + Long.parseLong(
                startMatcher.find() ? startMatcher.group(1) : ""
        );

        var lengthMatcher = LENGTH_REGEX.matcher(content);
        var length = Integer.parseInt(
                lengthMatcher.find() ? lengthMatcher.group(1) : ""
        );

        var end = start + length - 1;

        var firstStep = calculateMaxStep(seed.length(), start);
        var maxStep = calculateMaxStep(seed.length(), end);
        var maxStoredSize = 2 * maxStep - 1;

        var string = generateString(seed, maxStoredSize);

        var password = new StringBuilder(length);
        var size = calculateSize(seed.length(), firstStep - 1);

        for (int step = firstStep; step <= maxStep; step++) {
            var previousSize = size;
            var nextSize = previousSize + step;

            var from = Math.max(start, previousSize + 1);
            var to = Math.min(end, nextSize);

            for (long position = from; position <= to; position++) {
                var offset = position - previousSize - 1;
                var index = (int) (2L * step - 2 - offset);

                password.append(string.charAt(index));
            }

            size = nextSize;
        }

        IO.println(password.toString());
    }

    private int calculateMaxStep(int seedLength, long end) {
        long size = seedLength;
        int step = 0;

        while (size < end) {
            size += ++step;
        }

        return step;
    }

    private long calculateSize(int seedLength, int step) {
        return seedLength + (long) step * (step + 1) / 2;
    }

    private StringBuilder generateString(String seed, int maxSize) {
        var string = new StringBuilder(maxSize);
        string.append(seed);

        for (int step = 1; string.length() < maxSize; step++) {
            var remaining = maxSize - string.length();
            var copyLength = Math.min(step, remaining);

            for (int j = 0; j < copyLength; j++) {
                string.append(string.charAt(2 * step - 2 - j));
            }
        }

        return string;
    }
}