package aoc2026.d1;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Part2 {
    static void main() throws IOException {
        var inputFilename = "Part2.Input.txt";
//        var inputFilename = "Part1.Input.txt";
        var input = "/Users/kcmoliveira/Dev/Java/advent-of-code/src/main/java/aoc2026/d1/" + inputFilename;
        var result = Files.readAllLines(Path.of(input))
                .stream().map(Long::valueOf)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream().sorted(Map.Entry.comparingByValue())
                .limit(3)
                .map(Map.Entry::getKey)
                .reduce(1L, (a, b) -> a * b)
                ;

        IO.println(result);
    }
}
