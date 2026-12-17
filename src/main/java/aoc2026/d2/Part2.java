package aoc2026.d2;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public class Part2 extends BaseChallenge {
    protected Part2(ExecutionMode executionMode) {
        super(executionMode);
    }

    static void main() throws Exception {
        var challenge = new Part2(ExecutionMode.RESPONSE);
        challenge.scenario();
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 1;
    }

    protected void scenario() throws Exception {
        var inputFilePath = this.getInputFilePath();
        var pattern = "roygbv";
        var patternWeight = pattern.chars()
                .mapToObj(charAt -> String.valueOf((char) charAt))
                .collect(Collectors.toMap(
                        Function.identity(),
                        charAt -> (long) (pattern.indexOf(charAt) > 0 ? pattern.indexOf(charAt) : pattern.length())
                ));

        IO.println(patternWeight);

        var patternContent = new StringBuilder(pattern);

        var inputContent = Files.readString(inputFilePath).chars()
                .mapToObj(charAt -> String.valueOf((char) charAt))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
//                .peek(a -> IO.println(a.getKey()))
//                .peek(a -> IO.println(patternWeight.get(a.getKey())))
                .sorted(Comparator.<Map.Entry<String, Long>, Long>comparing(a -> patternWeight.get(a.getKey())).reversed())
                .flatMap(charAtEntry -> LongStream.range(0, charAtEntry.getValue()).mapToObj(_ -> charAtEntry.getKey()))
                .collect(Collectors.joining());
        IO.println(inputContent);

        var currentIndex = new AtomicInteger(0);
        var total = new AtomicInteger(0);
        inputContent.chars().forEach(charAt -> {
            int foundIndex = patternContent.toString().indexOf(charAt, currentIndex.get()) - currentIndex.get();

            if (foundIndex == 0) {
                patternContent.setCharAt(currentIndex.get(), '*');
            }

            while (foundIndex < 1) {
                patternContent.append(pattern);
                foundIndex = patternContent.toString().indexOf(charAt, currentIndex.get()) - currentIndex.get();
            }

            currentIndex.addAndGet(foundIndex);
            total.addAndGet(foundIndex);

            StringBuilder sb = new StringBuilder(String.valueOf((char) charAt));
            IntStream.range(0, total.get() - 1).forEach(_ -> {
                sb.append(" ");
            });

            sb.append("^").append(".").append(currentIndex).append(".").append(foundIndex);

            IO.println(patternContent);
            IO.println(sb);
        });

        IO.println(total);
    }
}
