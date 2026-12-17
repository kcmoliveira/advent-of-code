
package aoc2026.d9;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

public class Part2 extends BaseChallenge {

    public static final String OBSTRUCTION_MARK = "#";
    public static final String DAMAGE_MARK = ".";
    public static final String VERTICAL_MARK = "|";
    public static final String HORIZONTAL_MARK = "-";
    public static final String TOP_LEFT_MARK = "F";
    public static final String TOP_RIGHT_MARK = "7";
    public static final String BOTTOM_LEFT_MARK = "L";
    public static final String BOTTOM_RIGHT_MARK = "J";

    protected Part2(ExecutionMode executionMode) {
        super(executionMode);
    }

    @Override
    protected int getNumberOfTestingFiles() {
        return 3;
    }

    static void main() throws Exception {
        var challenge = new Part2(ExecutionMode.RESPONSE);
        challenge.run();
    }

    public void scenario() throws Exception {
        var board = Files.readAllLines(getInputFilePath())
                .stream()
                .map(line -> new ArrayList<>(line.chars().mapToObj(charAt -> String.valueOf((char) charAt)).toList()))
                .toList();

        var microsecondsToPrint = Map.of(
                VERTICAL_MARK, 2L,
                HORIZONTAL_MARK, 3L,
                TOP_LEFT_MARK, 5L,
                TOP_RIGHT_MARK, 7L,
                BOTTOM_LEFT_MARK, 11L,
                BOTTOM_RIGHT_MARK, 13L
        );

        var solution = solve(board);

        if (solution == null) {
            throw new IllegalStateException("No solution found");
        }

//        solution.forEach(line -> IO.println(String.join("", line)));

        int lines = solution.size();
        int columns = solution.getFirst().size();

        long result = IntStream.range(0, lines * columns)
                .mapToLong(index -> {
                    int line = index / columns;
                    int column = index % columns;

                    var tile = solution.get(line).get(column);
                    Long microseconds = microsecondsToPrint.getOrDefault(tile, 0L);
                    microseconds *= (1 + line + (1000L * column));

                    return microseconds;
                }).sum();

        IO.println(result);
    }

    private List<ArrayList<String>> solve(List<ArrayList<String>> board) {
        resolveBoard(board);

        if (!isValid(board)) {
            return null;
        }

        if (hasPrematureCircuit(board)) {
            return null;
        }

        int lines = board.size();
        int columns = board.getFirst().size();

        for (int index = 0; index < lines * columns; index++) {
            int line = index / columns;
            int column = index % columns;

            if (!DAMAGE_MARK.equals(board.get(line).get(column))) {
                continue;
            }

            var coordinate = new Coordinate(line, column);

            for (var tile : List.of(
                    VERTICAL_MARK,
                    HORIZONTAL_MARK,
                    TOP_LEFT_MARK,
                    TOP_RIGHT_MARK,
                    BOTTOM_LEFT_MARK,
                    BOTTOM_RIGHT_MARK)) {

                if (!isCompatible(coordinate, tile, board)) {
                    continue;
                }

                var newBoard = copyBoard(board);

                newBoard.get(line).set(column, tile);

                var solution = solve(newBoard);

                if (solution != null) {
                    return solution;
                }
            }

            return null;
        }

        return isSingleCircuit(board) ? board : null;
    }

    private void resolveBoard(List<ArrayList<String>> board) {
        int lines = board.size();
        int columns = board.getFirst().size();

        boolean changed;

        do {
            changed = false;

            for (int index = 0; index < lines * columns; index++) {
                int line = index / columns;
                int column = index % columns;

                var coordinate = new Coordinate(line, column);

                if (!DAMAGE_MARK.equals(board.get(line).get(column))) {
                    continue;
                }

                var directions = getDirections(index, lines, columns, board);

                if (directions.size() == 2) {
                    if (directions.equals(Set.of(Direction.DOWN, Direction.RIGHT))) {
                        board.get(coordinate.line()).set(coordinate.column(), TOP_LEFT_MARK);
                    } else if (directions.equals(Set.of(Direction.LEFT, Direction.DOWN))) {
                        board.get(coordinate.line()).set(coordinate.column(), TOP_RIGHT_MARK);
                    } else if (directions.equals(Set.of(Direction.UP, Direction.RIGHT))) {
                        board.get(coordinate.line()).set(coordinate.column(), BOTTOM_LEFT_MARK);
                    } else if (directions.equals(Set.of(Direction.LEFT, Direction.UP))) {
                        board.get(coordinate.line()).set(coordinate.column(), BOTTOM_RIGHT_MARK);
                    } else if (directions.equals(Set.of(Direction.LEFT, Direction.RIGHT))) {
                        board.get(coordinate.line()).set(coordinate.column(), HORIZONTAL_MARK);
                    } else if (directions.equals(Set.of(Direction.UP, Direction.DOWN))) {
                        board.get(coordinate.line()).set(coordinate.column(), VERTICAL_MARK);
                    }

                    changed = true;
                }
            }

        } while (changed);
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

    private boolean isCompatible(Coordinate coordinate, String tile, List<ArrayList<String>> board) {
        int lines = board.size();
        int columns = board.getFirst().size();

        var directions = getTileDirections(tile);

        for (var direction : List.of(Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP)) {
            var next = move(coordinate, direction);

            boolean connected = directions.contains(direction);

            if (next.line() < 0 || next.line() >= lines || next.column() < 0 || next.column() >= columns) {
                if (connected) {
                    return false;
                }

                continue;
            }

            var nextTile = board.get(next.line()).get(next.column());

            if (DAMAGE_MARK.equals(nextTile)) {
                continue;
            }

            boolean neighbourConnected = getTileDirections(nextTile).contains(opposite(direction));

            if (connected != neighbourConnected) {
                return false;
            }
        }

        return true;
    }

    private boolean isValid(List<ArrayList<String>> board) {
        int lines = board.size();
        int columns = board.getFirst().size();

        for (int index = 0; index < lines * columns; index++) {
            int line = index / columns;
            int column = index % columns;

            var tile = board.get(line).get(column);

            if (OBSTRUCTION_MARK.equals(tile) || DAMAGE_MARK.equals(tile)) {
                continue;
            }

            if (!isCompatible(new Coordinate(line, column), tile, board)) {
                return false;
            }
        }

        return true;
    }

    private boolean hasPrematureCircuit(List<ArrayList<String>> board) {
        int lines = board.size();
        int columns = board.getFirst().size();

        long totalTraces = board.stream()
                .flatMap(List::stream)
                .filter(tile -> !OBSTRUCTION_MARK.equals(tile))
                .count();

        var visited = new HashSet<Coordinate>();

        for (int index = 0; index < lines * columns; index++) {
            int line = index / columns;
            int column = index % columns;

            var tile = board.get(line).get(column);

            if (OBSTRUCTION_MARK.equals(tile) || DAMAGE_MARK.equals(tile)) {
                continue;
            }

            var start = new Coordinate(line, column);

            if (!visited.add(start)) {
                continue;
            }

            var queue = new ArrayDeque<Coordinate>();
            queue.add(start);

            int circuitSize = 0;
            boolean closed = true;

            while (!queue.isEmpty()) {
                var current = queue.removeFirst();

                circuitSize++;

                var currentTile = board.get(current.line()).get(current.column());

                for (var direction : getTileDirections(currentTile)) {
                    var next = move(current, direction);

                    var nextTile = board.get(next.line()).get(next.column());

                    if (DAMAGE_MARK.equals(nextTile)) {
                        closed = false;
                        continue;
                    }

                    if (visited.add(next)) {
                        queue.addLast(next);
                    }
                }
            }

            if (closed && circuitSize < totalTraces) {
                return true;
            }
        }

        return false;
    }

    private boolean isSingleCircuit(List<ArrayList<String>> board) {
        int lines = board.size();
        int columns = board.getFirst().size();

        Coordinate start = null;
        int totalTraces = 0;

        for (int index = 0; index < lines * columns; index++) {
            int line = index / columns;
            int column = index % columns;

            if (OBSTRUCTION_MARK.equals(board.get(line).get(column))) {
                continue;
            }

            totalTraces++;

            if (start == null) {
                start = new Coordinate(line, column);
            }
        }

        if (start == null) {
            return false;
        }

        var visited = new HashSet<Coordinate>();

        Coordinate current = start;
        Coordinate previous = null;

        while (visited.add(current)) {
            var tile = board.get(current.line()).get(current.column());

            Coordinate next = null;

            for (var direction : getTileDirections(tile)) {
                var candidate = move(current, direction);

                if (!candidate.equals(previous)) {
                    next = candidate;
                    break;
                }
            }

            if (next == null) {
                return false;
            }

            previous = current;
            current = next;
        }

        return current.equals(start) && visited.size() == totalTraces;
    }

    private List<ArrayList<String>> copyBoard(List<ArrayList<String>> board) {
        return board.stream().map(ArrayList::new).toList();
    }

    private Set<Direction> getTileDirections(String tile) {
        return switch (tile) {
            case VERTICAL_MARK -> Set.of(Direction.UP, Direction.DOWN);
            case HORIZONTAL_MARK -> Set.of(Direction.LEFT, Direction.RIGHT);
            case TOP_LEFT_MARK -> Set.of(Direction.DOWN, Direction.RIGHT);
            case TOP_RIGHT_MARK -> Set.of(Direction.LEFT, Direction.DOWN);
            case BOTTOM_LEFT_MARK -> Set.of(Direction.UP, Direction.RIGHT);
            case BOTTOM_RIGHT_MARK -> Set.of(Direction.LEFT, Direction.UP);
            default -> Set.of();
        };
    }

    private Coordinate move(Coordinate coordinate, Direction direction) {
        return switch (direction) {
            case RIGHT -> new Coordinate(coordinate.line(), coordinate.column() + 1);
            case DOWN -> new Coordinate(coordinate.line() + 1, coordinate.column());
            case LEFT -> new Coordinate(coordinate.line(), coordinate.column() - 1);
            case UP -> new Coordinate(coordinate.line() - 1, coordinate.column());
            case DEAD_END -> throw new IllegalArgumentException("Invalid direction");
        };
    }

    private Direction opposite(Direction direction) {
        return switch (direction) {
            case RIGHT -> Direction.LEFT;
            case LEFT -> Direction.RIGHT;
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case DEAD_END -> Direction.DEAD_END;
        };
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
