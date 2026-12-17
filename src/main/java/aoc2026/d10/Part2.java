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
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class Part2 extends BaseChallenge {
    private static final String ROBOT = "@";
    private static final String CRYSTAL = "#";
    private static final String SHELTER = "S";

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

            var distances = computeDistances(area);

            int maxSteps = getMinimumRemainingSteps(robots, distances);
            int result = -1;

            while (result == -1) {
                IO.println("Max steps: " + maxSteps);

                result = findSolution(robots, area, distances, maxSteps);

                if (result == -1) {
                    maxSteps++;
                }
            }

            int totalByArea = result;

            total.updateAndGet(curr -> curr * totalByArea);

            IO.println("Area: " + totalByArea);
        });

        IO.println("Total: " + total);
    }

    private int findSolution(List<Coordinate> robots, List<List<String>> area, Map<Coordinate, Integer> distances, int maxSteps) {
        var computed = new HashSet<List<Coordinate>>();
        var queue = new ArrayDeque<State>();

        computed.add(List.copyOf(robots));
        queue.add(new State(List.copyOf(robots), 0));

        while (!queue.isEmpty()) {
            var current = queue.removeFirst();

            if (areAllInShelters(current.robots(), area)) {
                return current.steps();
            }

            if (current.steps() >= maxSteps) {
                continue;
            }

            for (var direction : Direction.values()) {
                var nextRobots = moveRobots(current.robots(), direction, area);

                int nextSteps = current.steps() + 1;
                int remainingSteps = getMinimumRemainingSteps(nextRobots, distances);

                if (remainingSteps > maxSteps - nextSteps) {
                    continue;
                }

                if (computed.add(nextRobots)) {
                    queue.addLast(new State(nextRobots, nextSteps));
                }
            }
        }

        IO.println("Computed: " + computed.size());

        return -1;
    }

    private Map<Coordinate, Integer> computeDistances(List<List<String>> area) {
        var distances = new HashMap<Coordinate, Integer>();
        var queue = new ArrayDeque<Coordinate>();

        int lines = area.size();
        int columns = area.getFirst().size();

        for (int index = 0; index < lines * columns; index++) {
            int lineIndex = index / columns;
            int columnIndex = index % columns;
            var coordinate = new Coordinate(lineIndex, columnIndex);

            if (SHELTER.equals(area.get(coordinate.line()).get(coordinate.column()))) {
                distances.put(coordinate, 0);
                queue.addLast(coordinate);
            }
        }

        while (!queue.isEmpty()) {
            var current = queue.removeFirst();
            var distance = distances.get(current);

            for (var direction : Direction.values()) {
                var next = current.move(direction);

                if (isWalkable(next, area) && !distances.containsKey(next)) {
                    distances.put(next, distance + 1);
                    queue.addLast(next);
                }
            }
        }

        return distances;
    }

    private int getMinimumRemainingSteps(List<Coordinate> robots, Map<Coordinate, Integer> distances) {
        int maxDistance = 0;

        for (var robot : robots) {
            maxDistance = Math.max(maxDistance, distances.getOrDefault(robot, Integer.MAX_VALUE));
        }

        return maxDistance;
    }

    private List<Coordinate> moveRobots(List<Coordinate> robots, Direction direction, List<List<String>> area) {
        var nextRobots = new ArrayList<Coordinate>(robots.size());

        for (var robot : robots) {
            var next = robot.move(direction);

            if (isWalkable(next, area)) {
                nextRobots.add(next);
            } else {
                nextRobots.add(robot);
            }
        }

        boolean changed;

        do {
            changed = false;

            for (int index = 0; index < robots.size(); index++) {
                var current = robots.get(index);
                var next = nextRobots.get(index);

                if (!current.equals(next)) {
                    int occupiedBy = robots.indexOf(next);

                    if (occupiedBy >= 0 && nextRobots.get(occupiedBy).equals(robots.get(occupiedBy))) {
                        nextRobots.set(index, current);
                        changed = true;
                    }
                }
            }
        } while (changed);

        return List.copyOf(nextRobots);
    }

    private boolean areAllInShelters(List<Coordinate> robots, List<List<String>> area) {
        return robots.stream().allMatch(robot -> SHELTER.equals(area.get(robot.line()).get(robot.column())));
    }

    private boolean isWalkable(Coordinate coordinate, List<List<String>> area) {
        int lines = area.size();
        int columns = area.getFirst().size();

        if (coordinate.line() < 0 ||
                coordinate.line() >= lines ||
                coordinate.column() < 0 ||
                coordinate.column() >= columns) {
            return false;
        }

        return !CRYSTAL.equals(area.get(coordinate.line()).get(coordinate.column()));
    }

    private boolean isRobot(int line, int column, List<List<String>> area) {
        return ROBOT.equals(area.get(line).get(column));
    }

    private record State(List<Coordinate> robots, int steps) { }

    private record Coordinate(int line, int column) {
        Coordinate move(Direction direction) {
            return switch (direction) {
                case RIGHT -> new Coordinate(line, column + 1);
                case DOWN -> new Coordinate(line + 1, column);
                case LEFT -> new Coordinate(line, column - 1);
                case UP -> new Coordinate(line - 1, column);
            };
        }
    }

    private enum Direction {
        RIGHT,
        DOWN,
        LEFT,
        UP
    }
}