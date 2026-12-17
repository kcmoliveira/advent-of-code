package aoc2026.d3;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class Part2 extends BaseChallenge {
    private static final String TREE_MARK = "#";

    protected Part2(ExecutionMode executionMode) {
        super(executionMode);
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 8;
    }

    static void main() throws Exception {
        var challenge = new Part2(ExecutionMode.RESPONSE);
        challenge.run();
    }

    public void scenario() throws Exception {
        var inputFilePath = getInputFilePath();
//        IO.println(inputFilePath);

//        if (!inputFilePath.toString().contains("TESTING.2")) {
//            return;
//        }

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
                    var pairs = IntStream.rangeClosed(0, lineIndex.get())
                            .mapToObj(innerLineIndex -> {
                                return IntStream.range(0, columnIndex.get())
                                        .filter(innerColumnIndex -> TREE_MARK.equals(allLines.get(innerLineIndex).get(innerColumnIndex)))
                                        .mapToObj(innerColumnIndex -> {
                                            var part1 = new TreePoint(lineIndex.get(), columnIndex.get());
                                            var part2 = new TreePoint(innerLineIndex, innerColumnIndex);
                                            return new TreePointPair(part1, part2, columnIndex.get() - innerColumnIndex, lineIndex.get() - innerLineIndex);
                                        }).toList();
                            }).flatMap(List::stream).toList();


                    pairs.forEach(treePointPair -> {
                        if (isFound(allLines, treePointPair.part1(), treePointPair.distanceH, treePointPair.distanceV) && isFound(allLines, treePointPair.part2(), treePointPair.distanceH, treePointPair.distanceV)) {
                            counter.incrementAndGet();
                        }
                    });
                }

                columnIndex.incrementAndGet();
            });

            lineIndex.incrementAndGet();
        });

        IO.println(inputFilePath.getFileName() + " Result: " + counter);
    }

    private boolean isFound(List<List<String>> allLines, TreePoint point, int distanceH, int distanceV) {
        if (point.line - distanceH >= 0 && point.column + distanceV < allLines.get(point.line - distanceH).size()) {
            var potential = allLines.get(point.line - distanceH).get(point.column + distanceV);

            return TREE_MARK.equals(potential);
        }

        return false;
    }

    record TreePoint(int line, int column) {}
    record TreePointPair(TreePoint part1, TreePoint part2, int distanceH, int distanceV) {}
}
