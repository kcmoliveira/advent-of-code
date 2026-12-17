package aoc2026.d11;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class Part2 extends BaseChallenge {
    private static final String PLUS = "+";
    private static final String MINUS = "-";
    private static final String GREATER_THAN = ">";
    private static final String LESS_THAN = "<";
    private static final String IF = "if";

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

    private record Range(long min, long max) {
        long size() {
            return max - min + 1;
        }
    }

    public void scenario() throws Exception {
        var instructions = Files.readAllLines(getInputFilePath())
                .stream()
                .map(line -> Arrays.asList(line.substring(line.indexOf("=")).replace("=", "").trim().split("\\s+")))
                .toList()
                .reversed();

        List<Range> possibleAccs = new ArrayList<>();
        possibleAccs.add(new Range(2026L, 2026L));

        for (var tokens : instructions) {
            List<Range> previousAccs = new ArrayList<>();

            boolean hasCondition = tokens.contains(IF);

            for (var acc : possibleAccs) {
                Range amountForInstruction;

                if (PLUS.equals(tokens.get(1))) {
                    long value = Long.parseLong(tokens.get(2));

                    amountForInstruction = new Range(acc.min() - value, acc.max() - value);
                } else {
                    long value = Long.parseLong(tokens.getFirst());

                    amountForInstruction = new Range(value - acc.max(), value - acc.min());
                }

                if (!hasCondition) {
                    previousAccs.add(amountForInstruction);
                } else {
                    var operation = tokens.get(5);
                    var compareTo = Long.parseLong(tokens.get(6));

                    if (GREATER_THAN.equals(operation)) {
                        addRange(previousAccs, Math.max(amountForInstruction.min(), compareTo + 1), amountForInstruction.max());

                        addRange(previousAccs, acc.min(), Math.min(acc.max(), compareTo));
                    } else {
                        addRange(previousAccs, amountForInstruction.min(), Math.min(amountForInstruction.max(), compareTo - 1));

                        addRange(previousAccs, Math.max(acc.min(), compareTo), acc.max());
                    }
                }
            }

            possibleAccs = mergeRanges(previousAccs);
        }

        IO.println(possibleAccs.stream().mapToLong(Range::size).sum());
    }

    private void addRange(List<Range> ranges, long min, long max) {
        if (min <= max) {
            ranges.add(new Range(min, max));
        }
    }

    private List<Range> mergeRanges(List<Range> ranges) {
        if (ranges.isEmpty()) {
            return ranges;
        }

        ranges.sort(Comparator.comparingLong(Range::min));

        List<Range> merged = new ArrayList<>();
        Range current = ranges.getFirst();

        for (int index = 1; index < ranges.size(); index++) {
            var next = ranges.get(index);

            if (next.min() <= current.max() + 1) {
                current = new Range(current.min(), Math.max(current.max(), next.max()));
            } else {
                merged.add(current);
                current = next;
            }
        }

        merged.add(current);

        return merged;
    }
}