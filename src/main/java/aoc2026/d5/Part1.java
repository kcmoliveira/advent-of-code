package aoc2026.d5;

import aoc2026.BaseChallenge;
import aoc2026.ExecutionMode;
import com.google.common.collect.Lists;

import java.nio.file.Files;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.IntStream;


public class Part1 extends BaseChallenge {
    public static final String REGEX = "\\[(.*?)\\]";
    private static final Pattern PLACEHOLDER = Pattern.compile(REGEX);
    private static final int MAX_BUTTONS = 3;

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
//        IO.println(inputFilePath);

        var line = Files.readString(inputFilePath);

        var matcher = PLACEHOLDER.matcher(line);
        var buttons = new HashSet<String>();
        while (matcher.find()) {
            buttons.add(matcher.group(1).trim());
        }

        var combinations = IntStream.rangeClosed(1, Math.min(3, buttons.size()))
                .boxed()
                .flatMap(k -> Lists.cartesianProduct(Collections.nCopies(k, List.copyOf(buttons))).stream())
                .toList();

        var possibleNumber = new HashSet<Long>();
        combinations.forEach(permutation -> {
            var sb = new StringBuilder("0");

//            IO.println(permutation);
            permutation.forEach(button -> {
                if (isDigit(button)) {
                    sb.append(button);
                } else if (isMultiply(button)) {
                    var currentAsNumber = Long.parseLong(sb.toString());
                    var toMultiply = Long.parseLong(button.replace("*", ""));
                    sb.setLength(0);
                    sb.append(currentAsNumber * toMultiply);
                } else if (isDivision(button)) {
                    var currentAsNumber = Long.parseLong(sb.toString());
                    var toDivide = Long.parseLong(button.replace("/", ""));
                    sb.setLength(0);
                    sb.append(currentAsNumber / toDivide);
                } else if (isReplace(button)) {
                    String[] split = button.split("->");
                    var newValue = sb.toString().replace(split[0], split[1]);
                    sb.setLength(0);
                    sb.append(newValue);
                } else if (isOct(button) && !sb.isEmpty()) {
                    var newValue = Long.toOctalString(Long.parseLong(sb.toString()));
                    sb.setLength(0);
                    sb.append(newValue);
                } else if (isBksp(button) && !sb.isEmpty() && !"0".contentEquals(sb)) {
                    var newValue = sb.substring(0, sb.length() - 1);
                    sb.setLength(0);
                    sb.append(newValue.isEmpty() ? "0" : newValue);
                }
            });

            if (!sb.isEmpty()) {
                IO.print(permutation);
                IO.println(": " + sb);
            }
            possibleNumber.add(sb.isEmpty() ? 0L : Long.parseLong(sb.toString()));
        });

        IO.println(possibleNumber.stream().sorted().toList());
        IO.println(possibleNumber.stream().mapToLong(a -> a).sum());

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
