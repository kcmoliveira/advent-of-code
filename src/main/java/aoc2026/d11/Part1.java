package aoc2026.d11;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;


public class Part1 extends BaseChallenge {
    private static final String ACC = "acc";
    private static final String PLUS = "+";
    private static final String MINUS = "-";
    private static final String GREATER_THAN = ">";
    private static final String LESS_THAN = "<";
    private static final String IF = "if";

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
        var instructions = Files.readAllLines(getInputFilePath())
                .stream()
                .map(line -> Arrays.asList(line.substring(line.indexOf("=")).replace("=", "").trim().split("\\s+")))
                .toList();


//        instructions.forEach(IO::println);

        var acc = new AtomicLong(2026);
        instructions.forEach(tokens -> {
            long amountForInstruction = 0L;

            boolean isToApply = true;
            for (int index = 0; index < tokens.size(); index++) {
                var token = tokens.get(index);
                var next = getNext(index, tokens);

                if (isNumber(token)) {
                    amountForInstruction += Long.parseLong(token);
                } else if (ACC.equals(token)) {
                    amountForInstruction += acc.get();
                } else if (PLUS.equals(token) && next.isPresent()) {
                    var nextToken = next.get();
                    long nextValue = 0;

                    if (isNumber(nextToken)) {
                        nextValue = Long.parseLong(nextToken);
                    }

                    if (ACC.equals(nextToken)) {
                        nextValue = acc.get();
                    }
                    amountForInstruction += nextValue;
                    index += 1;
                } else if (MINUS.equals(token) && next.isPresent()) {
                    var nextToken = next.get();
                    long nextValue = 0;

                    if (isNumber(nextToken)) {
                        nextValue = Long.parseLong(nextToken);
                    }

                    if (ACC.equals(nextToken)) {
                        nextValue = acc.get();
                    }
                    amountForInstruction -= nextValue;
                    index += 1;
                } else if (IF.equals(token)) {
                    var operation = tokens.get(index + 2);
                    var compareTo = tokens.get(index + 3);

                    int isGreaterOrLEss = GREATER_THAN.equals(operation) ? 1 : -1;
                    isToApply = Long.compare(acc.get(), Long.parseLong(compareTo)) == isGreaterOrLEss;
                    index += 3;
                }
            }

            if (isToApply) {
                acc.set(amountForInstruction);
            }

            IO.print(tokens + "=");
            IO.print(amountForInstruction);
            IO.println("; " + acc);
        });

        IO.println(acc.get());
    }

    private Optional<String> getNext(int current, List<String> tokens) {
        return current + 1 < tokens.size() ? Optional.of(tokens.get(current + 1)) : Optional.empty();
    }

    private boolean isNumber(String value) {
        try {
            Long.parseLong(value);

            return true;
        } catch (NumberFormatException _) {
        }

        return false;
    }
}
