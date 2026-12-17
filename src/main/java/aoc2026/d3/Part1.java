package aoc2026.d3;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class Part1 extends BaseChallenge {
    private static final String TREE_MARK = "#";

    protected Part1(ExecutionMode executionMode) {
        super(executionMode);
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 10;
    }

    static void main() throws Exception {
        var challenge = new Part1(ExecutionMode.RESPONSE);
        challenge.run();
    }

    public void scenario() throws Exception {
        var inputFilePath = getInputFilePath();
//        IO.println(inputFilePath);

        var lineIndex = new AtomicInteger();
        var allLines = Files.readAllLines(inputFilePath)
                .stream()
                .map(line -> line.chars().mapToObj(charAt -> String.valueOf((char) charAt)).toList())
                .toList();

        var counter = new AtomicInteger();
        allLines.forEach(lineList -> {
//            IO.println(lineList);

            var columnIndex = new AtomicInteger();
            lineList.forEach(element -> {
                if (TREE_MARK.equals(element)) {
                    var pairs = IntStream.range(0, columnIndex.get())
                            .filter(innerIndex -> TREE_MARK.equals(lineList.get(innerIndex)))
                            .mapToObj(innerColumnIndex -> {
                                var part1 = new TreePoint(lineIndex.get(), columnIndex.get());
                                var part2 = new TreePoint(lineIndex.get(), innerColumnIndex);
                                return new TreePointPair(part1, part2, columnIndex.get() - innerColumnIndex);
                            }).toList();

                    pairs.forEach(treePointPair -> {
                        if (isFound(allLines, treePointPair.part1(), treePointPair.distance) && isFound(allLines, treePointPair.part2(), treePointPair.distance)) {
                            counter.incrementAndGet();
                        }
                    });
                }

                columnIndex.incrementAndGet();
            });

            lineIndex.incrementAndGet();
        });

        IO.println("Result: " + counter);
    }

    private boolean isFound(List<List<String>> allLines, TreePoint point, int distance) {
        if (point.line - distance >= 0 && point.column <= allLines.get(point.line - distance).size()) {
            var potential = allLines.get(point.line - distance).get(point.column);

            return TREE_MARK.equals(potential);
        }

        return false;
    }

    record TreePoint(int line, int column) {}
    record TreePointPair(TreePoint part1, TreePoint part2, int distance) {}
}
