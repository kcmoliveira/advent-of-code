package aoc2026.d10;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;


public class Part1 extends BaseChallenge {
    private static final String ROBOT = "@";
    private static final String CRYSTAL = "#";
    private static final String PATH = ".";
    private static final String SHELTER = "S";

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
        var areas = Arrays.stream(Files.readString(getInputFilePath())
                .split("\n\n"))
                .map(area -> Arrays.stream(area.split("\n"))
                        .map(line -> line.chars().mapToObj(charAt -> String.valueOf((char) charAt)).toList())
                        .toList()
                )
                .toList();

        var total = new AtomicLong(1);

        areas.forEach(area -> {
            var robots = new ArrayList<Coordinate>();
            int lines = area.size();
            int columns = area.getFirst().size();

            for (int index = 0; index < lines * columns; index++) {
                int lineIndex = index / columns;
                int columnIndex = index % columns;

                if (isRobot(lineIndex, columnIndex, area)) {
                    robots.add(new Coordinate(lineIndex, columnIndex));
                }
            }
            IO.println(robots);

            var robotsPaths = new HashMap<Coordinate, List<Direction>>();

            var totalByArea = new AtomicLong(0L);
            robots.forEach(robot -> {
                var computed = new HashSet<Coordinate>();
                var queue = new ArrayDeque<Coordinate>();
                computed.add(robot);
                queue.push(robot);

                while (true) {
                    var currentPath = queue.peek();
                    if (SHELTER.equals(area.get(currentPath.line()).get(currentPath.column()))) {
                        break;
                    }

                    int start = currentPath.line() * columns + currentPath.column();
                    var paths = robotsPaths.computeIfAbsent(currentPath, _ -> new ArrayList<>(getDirections(start, lines, columns, area, computed)));

                    if (!paths.isEmpty()) {
                        var direction = paths.removeFirst();
                        var nextPath = currentPath.move(direction);
                        queue.push(nextPath);
                        computed.add(nextPath);
                    } else {
                        computed.remove(currentPath);
                        queue.pop();
                    }
                }

                totalByArea.updateAndGet(curr -> curr + (queue.size() - 1));
                IO.println(robot + ": " + (queue.size() - 1));
            });

            total.updateAndGet(curr -> curr * (long) totalByArea.get());
        });

        IO.println("Total: " + total);
    }

    private boolean isRobot(int line, int column, List<List<String>> area) {
        return ROBOT.equals(area.get(line).get(column));
    }

    private Set<Direction> getDirections(int currentIndex, int lines, int columns, List<List<String>> area, Set<Coordinate> computed) {
        int line = currentIndex / columns;
        int column = currentIndex % columns;

        if (area.get(line).get(column).equals(CRYSTAL)) {
            return Set.of();
        }

        List<String> walkable = List.of(PATH, SHELTER);
        var directions = new HashSet<Direction>();

        if (column < columns - 1 && ! computed.contains(new Coordinate(line, column + 1))) {
            var nextElement = area.get(line).get(column + 1);
            if (walkable.contains(nextElement)) {
                directions.add(Direction.RIGHT);
            }
        }

        if (line < lines - 1 && ! computed.contains(new Coordinate(line + 1, column))) {
            var nextElement = area.get(line + 1).get(column);
            if (walkable.contains(nextElement)) {
                directions.add(Direction.DOWN);
            }
        }

        if (column > 0 && ! computed.contains(new Coordinate(line, column - 1))) {
            var nextElement = area.get(line).get(column - 1);
            if (walkable.contains(nextElement)) {
                directions.add(Direction.LEFT);
            }
        }

        if (line > 0 && ! computed.contains(new Coordinate(line - 1, column))) {
            var nextElement = area.get(line - 1).get(column);
            if (walkable.contains(nextElement)) {
                directions.add(Direction.UP);
            }
        }

        return directions;
    }

    private record Coordinate (int line, int column) {
        Coordinate move(Direction direction) {
            return switch (direction) {
                case RIGHT -> new Coordinate(this.line(), this.column() + 1);
                case DOWN -> new Coordinate(this.line() + 1, this.column());
                case LEFT -> new Coordinate(this.line(), this.column() - 1);
                case UP -> new Coordinate(this.line() - 1, this.column());
                default -> throw new IllegalArgumentException();
            };
        }
    }

    private enum Direction {
        RIGHT,
        DOWN,
        LEFT,
        UP,
        DEAD_END
    }
}
