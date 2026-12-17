package aoc2026.d5;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;
import com.google.common.collect.Lists;

import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.IntStream;


public class Part2 extends BaseChallenge {
    public static final String REGEX = "\\[(.*?)\\]";
    private static final Pattern PLACEHOLDER = Pattern.compile(REGEX);
    private static final int MAX_BUTTONS = 3;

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
        var line = Files.readString(inputFilePath);

        var matcher = PLACEHOLDER.matcher(line);
        var buttons = new HashSet<String>();

        while (matcher.find()) {
            buttons.add(matcher.group(1).trim());
        }

        var possibleNumber = new HashSet<Long>();
        var queue = new ArrayDeque<Long>();

        possibleNumber.add(0L);
        queue.add(0L);

        while (!queue.isEmpty()) {
            var current = queue.removeFirst();

            buttons.forEach(button -> {
                var sb = new StringBuilder(current.toString());

                if (isDigit(button)) {
                    var newValue = sb.toString().equals("0")
                            ? button : sb + button;

                    if (canApplyOperation(newValue)) {
                        sb.setLength(0);
                        sb.append(newValue);
                    }

                } else if (isMultiply(button)) {
                    var currentAsNumber = Long.parseLong(sb.toString());
                    var toMultiply = Long.parseLong(button.replace("*", ""));
                    var newValue = currentAsNumber * toMultiply;

                    if (canApplyOperation(newValue)) {
                        sb.setLength(0);
                        sb.append(newValue);
                    }

                } else if (isDivision(button)) {
                    var currentAsNumber = Long.parseLong(sb.toString());
                    var toDivide = Long.parseLong(button.replace("/", ""));
                    var newValue = currentAsNumber / toDivide;

                    if (canApplyOperation(newValue)) {
                        sb.setLength(0);
                        sb.append(newValue);
                    }

                } else if (isReplace(button)) {
                    String[] split = button.split("->");
                    var newValue = sb.toString().replace(split[0], split[1]);

                    if (canApplyOperation(newValue)) {
                        sb.setLength(0);
                        sb.append(newValue);
                    }

                } else if (isOct(button) && !sb.isEmpty()) {
                    var newValue = Long.toOctalString(
                            Long.parseLong(sb.toString())
                    );

                    if (canApplyOperation(newValue)) {
                        sb.setLength(0);
                        sb.append(newValue);
                    }

                } else if (isBksp(button) && !sb.isEmpty()
                        && !"0".contentEquals(sb)) {

                    var newValue = sb.substring(0, sb.length() - 1);
                    sb.setLength(0);
                    sb.append(newValue.isEmpty() ? "0" : newValue);
                }

                var result = Long.parseLong(sb.toString());

                if (possibleNumber.add(result)) {
                    queue.addLast(result);
                }
            });
        }

        IO.println(possibleNumber.stream().sorted().toList());
        IO.println(possibleNumber.stream().mapToLong(a -> a).sum());
    }

    private boolean canApplyOperation(Long newValue) {
        return newValue.toString().length() <= 4;
    }

    private boolean canApplyOperation(String newValue) {
        return newValue.length() <= 4;
    }

    private boolean isDigit(String string) {
        try {
            Long.parseLong(string);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isMultiply(String string) {
        return string.matches("^\\*\\d+");
    }

    private boolean isDivision(String string) {
        return string.matches("/\\d+");
    }

    private boolean isReplace(String string) {
        return string.matches("\\d+->\\d+");
    }

    private boolean isOct(String string) {
        return "oct".equals(string);
    }

    private boolean isBksp(String string) {
        return "bksp".equals(string);
    }
}
