package aoc2026.d9;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;


public class Part1 extends BaseChallenge {

    public static final String OBSTRUCTION_MARK = "#";
    public static final String DAMAGE_MARK = ".";
    public static final String VERTICAL_MARK = "|";
    public static final String HORIZONTAL_MARK = "-";
    public static final String TOP_LEFT_MARK = "F";
    public static final String TOP_RIGHT_MARK = "7";
    public static final String BOTTOM_LEFT_MARK = "L";
    public static final String BOTTOM_RIGHT_MARK = "J";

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
        var board = Files.readAllLines(getInputFilePath())
                .stream()
                .map(line -> new ArrayList<>(line.chars().mapToObj(charAt -> String.valueOf((char) charAt)).toList()))
                .toList();

//        board.forEach(IO::println);

        var processed = new HashSet<Coordinate>();
        var microsecondsToPrint = Map.of(
                VERTICAL_MARK, 2L,
                HORIZONTAL_MARK, 3L,
                TOP_LEFT_MARK, 5L,
                TOP_RIGHT_MARK, 7L,
                BOTTOM_LEFT_MARK, 11L,
                BOTTOM_RIGHT_MARK, 13L
        );

        int lines = board.size();
        int columns = board.getFirst().size();

        boolean changed;
        int step = 0;
        do {
            changed = false;
//            IO.println("Step: " + step);

            for (int index = 0; index < lines * columns; index++) {
                int line = index / columns;
                int column = index % columns;

                var coordinate = new Coordinate(line, column);
                if (processed.contains(coordinate)) {
                    continue;
                }

                var directions = getDirections(index, lines, columns, board);

                if (directions.size() == 2) {
                    if (directions.equals(Set.of(Direction.DOWN, Direction.RIGHT))) {
                        processed.add(coordinate);
                        board.get(coordinate.line()).set(coordinate.column(), TOP_LEFT_MARK);
                    } else if (directions.equals(Set.of(Direction.LEFT, Direction.DOWN))) {
                        processed.add(coordinate);
                        board.get(coordinate.line()).set(coordinate.column(), TOP_RIGHT_MARK);
                    } else if (directions.equals(Set.of(Direction.UP, Direction.RIGHT))) {
                        processed.add(coordinate);
                        board.get(coordinate.line()).set(coordinate.column(), BOTTOM_LEFT_MARK);
                    } else if (directions.equals(Set.of(Direction.LEFT, Direction.UP))) {
                        processed.add(coordinate);
                        board.get(coordinate.line()).set(coordinate.column(), BOTTOM_RIGHT_MARK);
                    } else if (directions.equals(Set.of(Direction.LEFT, Direction.RIGHT))) {
                        processed.add(coordinate);
                        board.get(coordinate.line()).set(coordinate.column(), HORIZONTAL_MARK);
                    } else if (directions.equals(Set.of(Direction.UP, Direction.DOWN))) {
                        processed.add(coordinate);
                        board.get(coordinate.line()).set(coordinate.column(), VERTICAL_MARK);
                    }
                    changed = true;
                }
            }

//            board.forEach(IO::println);
//            IO.println("-----------------");
            step++;
        } while (changed);

        long result = IntStream.range(0, lines * columns)
                .mapToLong(index -> {
                    int line = index / columns;
                    int column = index % columns;

                    var tile = board.get(line).get(column);
                    Long microseconds = microsecondsToPrint.getOrDefault(tile, 0L);
                    microseconds *= (1 + line + (1000L * column));

                    return microseconds;
                }).sum();

        IO.println(result);
        IO.println(board.stream()
                .flatMap(List::stream)
                .filter(DAMAGE_MARK::equals)
                .count());
    }

    private Set<Direction> getDirections(int currentIndex, int lines, int columns, List<ArrayList<String>> board) {
        int line = currentIndex / columns;
        int column = currentIndex % columns;

        if (board.get(line).get(column).equals(OBSTRUCTION_MARK)) {
            return Set.of();
        }

        var directions = new HashSet<Direction>();
        if (column < columns - 1) {
            var nextElement = board.get(line).get(column + 1);
            if (List.of(DAMAGE_MARK, HORIZONTAL_MARK, TOP_RIGHT_MARK, BOTTOM_RIGHT_MARK).contains(nextElement)) {
                directions.add(Direction.RIGHT);
            }
        }

        if (line < lines - 1) {
            var nextElement = board.get(line + 1).get(column);
            if (List.of(DAMAGE_MARK, VERTICAL_MARK, BOTTOM_LEFT_MARK, BOTTOM_RIGHT_MARK).contains(nextElement)) {
                directions.add(Direction.DOWN);
            }
        }

        if (column > 0) {
            var nextElement = board.get(line).get(column - 1);
            if (List.of(DAMAGE_MARK, HORIZONTAL_MARK, TOP_LEFT_MARK, BOTTOM_LEFT_MARK).contains(nextElement)) {
                directions.add(Direction.LEFT);
            }
        }

        if (line > 0) {
            var nextElement = board.get(line - 1).get(column);
            if (List.of(DAMAGE_MARK, VERTICAL_MARK, TOP_LEFT_MARK, TOP_RIGHT_MARK).contains(nextElement)) {
                directions.add(Direction.UP);
            }
        }

        var toRemove = new HashSet<Direction>();
        if (directions.size() > 2) {
            for (var direction : directions) {
                switch (direction) {
                    case RIGHT -> {
                        var nextElement = board.get(line).get(column + 1);
                        if (DAMAGE_MARK.equals(nextElement)) {
                            toRemove.add(Direction.RIGHT);
                        }
                    }
                    case DOWN -> {
                        var nextElement = board.get(line + 1).get(column);
                        if (DAMAGE_MARK.equals(nextElement)) {
                            toRemove.add(Direction.DOWN);
                        }
                    }
                    case LEFT -> {
                        var nextElement = board.get(line).get(column - 1);
                        if (DAMAGE_MARK.equals(nextElement)) {
                            toRemove.add(Direction.LEFT);
                        }
                    }
                    case UP -> {
                        var nextElement = board.get(line - 1).get(column);
                        if (DAMAGE_MARK.equals(nextElement)) {
                            toRemove.add(Direction.UP);
                        }
                    }
                }
            }
        }

        directions.removeAll(toRemove);
        return directions;
    }

    private record Coordinate(int line, int column) {}

    private enum Direction {
        RIGHT,
        DOWN,
        LEFT,
        UP,
        DEAD_END
    }
}
