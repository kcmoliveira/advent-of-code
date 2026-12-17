package aoc2026.d7;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.math.BigInteger;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class Part2 extends BaseChallenge {
    private static final String X_MARK = "X";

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
        var expressions = Files.readAllLines(getInputFilePath())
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

                    var elements = expression.split("\\s+");

                    switch (elements[0].trim()) {
                        case "at" -> {
                            String[] coordinates = elements[1].split(",");

                            atPoint = new Point(
                                    Integer.parseInt(coordinates[0]),
                                    Integer.parseInt(coordinates[1])
                            );

                            operation = "at";
                        }

                        case "between" -> {
                            between1 = elements[1];
                            between2 = elements[3];
                            operation = "between";
                        }

                        default -> {
                            String[] coordinates = elements[0].split(",");

                            fromPoint = new Point(
                                    Integer.parseInt(coordinates[0]),
                                    Integer.parseInt(coordinates[1])
                            );

                            from = elements[2];
                            operation = "from";
                        }
                    }

                    return new Instruction(
                            identifier,
                            operation,
                            atPoint,
                            fromPoint,
                            from,
                            between1,
                            between2
                    );
                })
                .map(Expression::of)
                .toList();

        var isolatedExpressions = new ArrayList<IsolatedExpression>();
        var result = new AtomicReference<Point>();

        expressions.forEach(expression -> {
            if (result.get() != null) {
                return;
            }

            IO.println("Original: " + expression);

            var replacedExpression = new AtomicReference<>(expression);

            isolatedExpressions.forEach(isolatedExpression ->
                    replacedExpression.set(
                            replacedExpression.get()
                                    .substitute(isolatedExpression)
                    )
            );

            var simplifiedExpression = replacedExpression.get();

            IO.println("Replaced: " + simplifiedExpression);

            if (simplifiedExpression.terms().isEmpty()) {
                if (!simplifiedExpression.result().equals(Point.ZERO)) {
                    throw new IllegalStateException(
                            "Inconsistent expression: " + simplifiedExpression
                    );
                }

                return;
            }

            var identifier = simplifiedExpression.terms()
                    .stream()
                    .map(ExpressionTerm::variable)
                    .filter(id -> !X_MARK.equals(id))
                    .sorted()
                    .findFirst()
                    .orElse(X_MARK);

            var isolatedExpression =
                    simplifiedExpression.isolate(identifier);

            IO.println("Isolated: " + isolatedExpression);

            if (X_MARK.equals(identifier)) {
                result.set(isolatedExpression.expression().result());
                return;
            }

            isolatedExpressions.add(isolatedExpression);

            IO.println("-------------------------------");
        });

        if (result.get() == null) {
            throw new IllegalStateException("Could not resolve X");
        }

        IO.println(result.get());
    }

    private record Expression(List<ExpressionTerm> terms, Point result) {
        static Expression of(Instruction instruction) {
            return switch (instruction.operation()) {
                case "at" -> of(
                        ExpressionTerm.at(instruction),
                        instruction.atPoint()
                );

                case "from" -> of(
                        ExpressionTerm.from(instruction),
                        instruction.offsetPoint()
                );

                case "between" -> of(
                        ExpressionTerm.between(instruction),
                        Point.ZERO
                );

                default -> throw new IllegalArgumentException();
            };
        }

        static Expression of(List<ExpressionTerm> terms, Point result) {
            return new Expression(terms, result).simplify();
        }

        IsolatedExpression isolate(String identifier) {
            var termForVariable = terms.stream()
                    .filter(term -> identifier.equals(term.variable()))
                    .findFirst()
                    .orElseThrow();

            var newTerms = terms.stream()
                    .filter(term -> !identifier.equals(term.variable()))
                    .map(ExpressionTerm::changeSign)
                    .map(term -> term.divide(termForVariable.factor()))
                    .toList();

            var newResult = result.divide(termForVariable.factor());

            return new IsolatedExpression(identifier, Expression.of(newTerms, newResult));
        }

        Expression substitute(IsolatedExpression isolatedExpression) {
            var identifier = isolatedExpression.variable();
            var expression = isolatedExpression.expression();

            var termForVariable = terms.stream()
                    .filter(term -> identifier.equals(term.variable()))
                    .findFirst()
                    .orElse(null);

            if (termForVariable == null) {
                return this;
            }

            var termFactor = termForVariable.factor();

            var newTerms = terms.stream()
                    .map(term -> {
                        if (identifier.equals(term.variable())) {
                            return expression.terms().stream()
                                    .map(expressionTerm -> expressionTerm.multiply(termFactor))
                                    .toList();
                        }

                        return List.of(term);
                    })
                    .flatMap(List::stream)
                    .toList();

            var newResult = result.subtract(expression.result().multiply(termFactor));

            return Expression.of(newTerms, newResult);
        }

        Expression simplify() {
            var simplifiedTerms = terms.stream()
                    .collect(Collectors.groupingBy(
                            ExpressionTerm::variable,
                            Collectors.reducing(
                                    Fraction.ZERO,
                                    ExpressionTerm::factor,
                                    Fraction::add
                            )
                    ))
                    .entrySet()
                    .stream()
                    .filter(entry -> !entry.getValue().isZero())
                    .map(entry -> ExpressionTerm.of(
                            entry.getValue(),
                            entry.getKey()
                    ))
                    .toList();

            return new Expression(simplifiedTerms, result);
        }

        @Override
        public String toString() {
            return formatTerms() + " = (" + result + ")";
        }

        String formatTerms() {
            if (terms.isEmpty()) {
                return "0";
            }

            var value = terms.stream()
                    .map(ExpressionTerm::toString)
                    .collect(Collectors.joining(""));

            return value.startsWith("+")
                    ? value.substring(1)
                    : value;
        }
    }

    private record ExpressionTerm(Fraction factor, String variable) {
        static List<ExpressionTerm> at(Instruction instruction) {
            return List.of(new ExpressionTerm(Fraction.ONE, instruction.identifier()));
        }

        static List<ExpressionTerm> from(Instruction instruction) {
            var identifier = new ExpressionTerm(Fraction.ONE, instruction.identifier());
            var from = new ExpressionTerm(Fraction.ONE.multiply(-1), instruction.from());

            return List.of(identifier, from);
        }

        static List<ExpressionTerm> between(Instruction instruction) {
            var identifier = new ExpressionTerm(Fraction.TWO, instruction.identifier());
            var between1 = new ExpressionTerm(Fraction.ONE.multiply(-1), instruction.between1());
            var between2 = new ExpressionTerm(Fraction.ONE.multiply(-1), instruction.between2());

            return List.of(identifier, between1, between2);
        }

        static ExpressionTerm of(Fraction fraction, String variable) {
            return new ExpressionTerm(fraction, variable);
        }

        ExpressionTerm changeSign() {
            return of(factor.multiply(-1), variable);
        }

        ExpressionTerm divide(Fraction number) {
            return of(factor.divide(number), variable);
        }

        ExpressionTerm multiply(Fraction other) {
            return of(factor.multiply(other), variable);
        }

        @Override
        public String toString() {
            var absolute = factor.abs();

            return (factor.isNegative() ? "-" : "+")
                    + (absolute.equals(Fraction.ONE)
                    ? ""
                    : absolute + "*")
                    + variable;
        }
    }

    private record IsolatedExpression(String variable, Expression expression) {

        @Override
        public String toString() {
            if (expression.terms().isEmpty()) {
                return variable + " = (" + expression.result() + ")";
            }

            if (expression.result().equals(Point.ZERO)) {
                return variable + " = " + expression.formatTerms();
            }

            return variable
                    + " = " + expression.formatTerms()
                    + " + (" + expression.result() + ")";
        }
    }

    private record Fraction(BigInteger numerator, BigInteger denominator) {
        static final Fraction ZERO = of(0, 1);
        static final Fraction ONE = of(1, 1);
        static final Fraction TWO = of(2, 1);

        Fraction {
            if (denominator.signum() == 0) {
                throw new ArithmeticException("Division by zero");
            }

            if (denominator.signum() < 0) {
                numerator = numerator.negate();
                denominator = denominator.negate();
            }

            var gcd = numerator.gcd(denominator);

            numerator = numerator.divide(gcd);
            denominator = denominator.divide(gcd);
        }

        static Fraction of(long numerator, long denominator) {
            return new Fraction(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
        }

        Fraction add(Fraction other) {
            return new Fraction(
                    numerator.multiply(other.denominator()).add(other.numerator().multiply(denominator)),
                    denominator.multiply(other.denominator())
            );
        }

        Fraction subtract(Fraction other) {
            return add(other.multiply(-1));
        }

        Fraction divide(Fraction factor) {
            return new Fraction(
                    numerator.multiply(factor.denominator()),
                    denominator.multiply(factor.numerator())
            );
        }

        Fraction multiply(Fraction factor) {
            return new Fraction(
                    numerator.multiply(factor.numerator()),
                    denominator.multiply(factor.denominator())
            );
        }

        Fraction multiply(int factor) {
            return multiply(of(factor, 1));
        }

        Fraction abs() {
            return new Fraction(
                    numerator.abs(),
                    denominator
            );
        }

        boolean isZero() {
            return numerator.signum() == 0;
        }

        boolean isNegative() {
            return numerator.signum() < 0;
        }

        @Override
        public String toString() {
            return numerator
                    + (denominator.equals(BigInteger.ONE)
                    ? ""
                    : "/" + denominator);
        }
    }

    private record Instruction(
            String identifier,
            String operation,
            Point atPoint,
            Point offsetPoint,
            String from,
            String between1,
            String between2) {
    }

    private record Point(Fraction x, Fraction y) {
        static final Point ZERO = new Point(0, 0);

        Point(int x, int y) {
            this(
                    Fraction.of(x, 1),
                    Fraction.of(y, 1)
            );
        }

        Point add(Point other) {
            return new Point(
                    x.add(other.x()),
                    y.add(other.y())
            );
        }

        Point subtract(Point other) {
            return new Point(
                    x.subtract(other.x()),
                    y.subtract(other.y())
            );
        }

        Point multiply(Fraction factor) {
            return new Point(
                    x.multiply(factor),
                    y.multiply(factor)
            );
        }

        Point divide(Fraction factor) {
            return new Point(
                    x.divide(factor),
                    y.divide(factor)
            );
        }

        @Override
        public String toString() {
            return x + "," + y;
        }
    }
}