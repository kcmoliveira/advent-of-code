package aoc2026.d6;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.stream.IntStream;


public class Part2 extends BaseChallenge {
    private static final String DASH = "-";
    private static final String COMMA = ",";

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
        var inputFilePath = getInputFilePath();

        var fullConnections = new HashMap<String, Set<String>>();

        Files.readAllLines(inputFilePath)
                .stream()
                .map(line -> line.split(DASH))
                .forEach(parts -> {
                    String origin = parts[0];
                    fullConnections.putIfAbsent(origin, new HashSet<>());

                    Arrays.stream(parts[1].split(COMMA))
                            .map(String::trim)
                            .forEach(destination -> {
                                fullConnections.putIfAbsent(destination, new HashSet<>());
                                fullConnections.get(origin).add(destination);
                                fullConnections.get(destination).add(origin);
                            });
                });

        var idToPoint = new HashMap<String, Point>();
        var pointToId = new HashMap<Point, String>();

        var firstCornerEntry = fullConnections.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .findFirst()
                .orElseThrow(IllegalStateException::new);

        idToPoint.put(firstCornerEntry.getKey(), new Point(0, 0));
        pointToId.put(new Point(0, 0), firstCornerEntry.getKey());

        var visited = new HashSet<String>();
        visited.add(firstCornerEntry.getKey());

        var current = new AtomicReference<>(firstCornerEntry.getKey());
        var x = new AtomicInteger(1);

        while (true) {
            var next = new AtomicReference<String>(null);

            fullConnections.get(current.get()).stream()
                    .filter(neighbor -> !visited.contains(neighbor)
                            && fullConnections.get(neighbor).size() <= 3)
                    .findFirst()
                    .ifPresent(neighbor -> {
                        var point = new Point(x.get(), 0);

                        idToPoint.put(neighbor, point);
                        pointToId.put(point, neighbor);

                        visited.add(neighbor);
                        next.set(neighbor);
                    });

            if (next.get() == null) {
                break;
            }

            current.set(next.get());
            x.incrementAndGet();

            if (fullConnections.get(current.get()).size() == 2) {
                break;
            }
        }

        int maxColumns = x.get();
        var y = new AtomicInteger(1);

        var referenceForNewLine = new AtomicReference<>(firstCornerEntry);

        while (visited.size() < fullConnections.size()) {
            var firstInNewLine = referenceForNewLine.get().getValue()
                    .stream()
                    .filter(neighbor -> !visited.contains(neighbor))
                    .findFirst()
                    .orElseThrow(IllegalStateException::new);

            var point = new Point(0, y.get());

            idToPoint.put(firstInNewLine, point);
            pointToId.put(point, firstInNewLine);

            visited.add(firstInNewLine);

            referenceForNewLine.set(
                    Map.entry(firstInNewLine, fullConnections.get(firstInNewLine))
            );

            var next = new AtomicReference<>(firstInNewLine);

            IntStream.range(1, maxColumns).forEach(column -> {
                var previousRowId = pointToId.get(
                        new Point(column, y.get() - 1)
                );

                var neighbors = fullConnections.get(next.get())
                        .stream()
                        .filter(Predicate.not(visited::contains))
                        .filter(n -> fullConnections.get(n).contains(previousRowId))
                        .findAny();

                neighbors.ifPresent(neighbor -> {
                    var neighborPoint = new Point(column, y.get());

                    idToPoint.put(neighbor, neighborPoint);
                    pointToId.put(neighborPoint, neighbor);

                    visited.add(neighbor);
                    next.set(neighbor);
                });
            });

            y.incrementAndGet();
        }

        IO.println(findRealPoint(
                idToPoint,
                new Point(47, 30),
                new Point(29, 59),
                new Point(56, 35),
                "2026"
        ));
    }

    private Point findRealPoint(
            Map<String, Point> idToPoint,
            Point real1, Point real2, Point real3,
            String targetId) {

        var relative1 = idToPoint.get("1");
        var relative2 = idToPoint.get("2");
        var relative3 = idToPoint.get("3");

        return IntStream.range(0, 8)
                .mapToObj(orientation -> GridTransform.fit(orientation, relative1, real1, relative2, real2))
                .flatMap(Optional::stream)
                .filter(transform -> transform.apply(relative3).equals(real3))
                .findFirst()
                .map(transform -> transform.apply(idToPoint.get(targetId)))
                .orElseThrow(IllegalStateException::new);
    }

    private record GridTransform(int orientation, Point offset) {
        static Optional<GridTransform> fit(
                int orientation,
                Point relative1, Point real1,
                Point relative2, Point real2) {

            var offset = real1.subtract(relative1.orient(orientation));

            var candidate = new GridTransform(orientation, offset);

            return candidate.apply(relative2).equals(real2)
                    ? Optional.of(candidate)
                    : Optional.empty();
        }

        Point apply(Point relativePoint) {
            return relativePoint
                    .orient(orientation)
                    .add(offset);
        }
    }

    private record Point(int x, int y) {
        Point add(Point other) {
            return new Point(x + other.x, y + other.y);
        }

        Point subtract(Point other) {
            return new Point(x - other.x, y - other.y);
        }

        Point orient(int orientation) {
            int px = (orientation >= 4) ? -x : x;
            return switch (orientation % 4) {
                case 0 -> new Point(px, y);
                case 1 -> new Point(-y, px);
                case 2 -> new Point(-px, -y);
                case 3 -> new Point(y, -px);
                default -> throw new IllegalArgumentException();
            };
        }
    }
}
