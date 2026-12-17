package aoc2026.d2;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class Part1 extends BaseChallenge {
    protected Part1(ExecutionMode executionMode) {
        super(executionMode);
    }

    static void main() throws Exception {
        var challenge = new Part1(ExecutionMode.TESTING);
        challenge.scenario();
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 1;
    }

    protected void scenario() throws Exception {
        var inputFilePath = this.getInputFilePath();
        var pattern = "roygbv";
        var patternContent = new StringBuilder(pattern);

        var inputContent = Files.readString(inputFilePath);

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
