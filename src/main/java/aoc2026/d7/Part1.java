package aoc2026.d7;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


public class Part1 extends BaseChallenge {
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
        var inputFilePath = getInputFilePath();

        var representations = Files.readAllLines(inputFilePath)
                .stream().map(line -> {
                    var split = line.split("is");

                    var identifier = split[0].trim();
                    var expression = split[1].trim();

                    Point atPoint = null;
                    String between1 = null;
                    String between2 = null;
                    String from = null;
                    Point fromPoint = null;
                    String operation;

                    var expressions = expression.split("\\s+");
                    switch (expressions[0].trim()) {
                        case "at" -> {
                            String[] coordinates = expressions[1].split(",");
                            atPoint = new Point(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]));
                            operation = "at";
                        }
                        case "between" -> {
                            between1 = expressions[1];
                            between2 = expressions[3];
                            operation = "between";
                        }
                        default -> {
                            String[] coordinates = expressions[0].split(",");
                            String xAsString = coordinates[0].substring(1);
                            String yAsString = coordinates[1].substring(1);

                            int xSign = coordinates[0].charAt(0) == '+' ? 1 : -1;
                            int ySign = coordinates[1].charAt(0) == '+' ? 1 : -1;

                            fromPoint = new Point(Integer.parseInt(xAsString) * xSign, Integer.parseInt(yAsString) * ySign);

                            from = expressions[2];
                            operation = "from";
                        }
                    }

//                    IO.println(identifier);
                    return new LineRepresentation(identifier, operation, atPoint, fromPoint, from, between1, between2);
                })
                .collect(Collectors.toMap(LineRepresentation::identifier, Function.identity(),(_, replacement) -> replacement));

        IO.println(resolve("SHOVEL", representations).toResponse());
    }

    private Point resolve(String lookup, Map<String, LineRepresentation> representations) {
        var representation = representations.get(lookup);

        if (representation == null) {
            throw new IllegalStateException();
        }

        switch (representation.operation) {
            case "at" -> {
                return representation.atPoint();
            }
            case "between" -> {
                var between1 = resolve(representation.between1(), representations);
                var between2 = resolve(representation.between2(), representations);

                return new Point((between2.x() + between1.x()) / 2, (between2.y() + between1.y()) / 2);
            }
            case "from" -> {
                var fromPoint = resolve(representation.from(), representations);
                var offsetPoint = representation.offsetPoint();

                return fromPoint.add(offsetPoint);
            }
            default -> throw new IllegalStateException();
        }
    }

    private record LineRepresentation(String identifier, String operation, Point atPoint, Point offsetPoint, String from, String between1, String between2) {}

    private record Point(int x, int y) {
        Point add(Point other) {
            return new Point(x + other.x, y + other.y);
        }

        Point subtract(Point other) {
            return new Point(x - other.x, y - other.y);
        }

        String toResponse() {
            return x + "," + y;
        }
    }
}
