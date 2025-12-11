import java.io.*;
import java.nio.file.*;
import java.util.*;

class Sol6 {
    List<List<Integer>> values = new ArrayList<>();
    List<Character> operators = new ArrayList<>();
    String testInput = "test_input.txt";
    String input = "input.txt";

    void readFromFile(String filename) throws IOException {
        for (String line : Files.readAllLines(Path.of(filename))) {
            String[] tokens = line.trim().split("\\s+");
            if (tokens[0].isEmpty()) continue;
            
            if (Character.isDigit(tokens[0].charAt(0))) {
                values.add(new ArrayList<>(Arrays.stream(tokens).map(Integer::parseInt).toList()));
            } else {
                for (String s : tokens) operators.add(s.charAt(0));
            }
        }
    }

    void readFromFileSecret(String filename) throws IOException {
        List<String> lines = new ArrayList<>(Files.readAllLines(Path.of(filename)));
        String lastLine = lines.removeLast();
        int maxLen = lines.stream().mapToInt(String::length).max().orElse(0);

        for (int i = 0; i < lines.size(); i++) values.add(new ArrayList<>());

        int pos = 0;
        for (int col = 0; col < maxLen; col++) {
            char opChar = col < lastLine.length() ? lastLine.charAt(col) : ' ';
            
            if (opChar == '*' || opChar == '+') {
                int padding = operators.isEmpty() || operators.getLast() == '+' ? 0 : 1;
                for (int k = pos - 1; k >= 0 && k < lines.size(); k++) {
                    values.get(k).add(padding);
                }
                operators.add(opChar);
                pos = 0;
            }

            StringBuilder num = new StringBuilder();
            for (int row = 0; row < lines.size(); row++) {
                String line = lines.get(row);
                if (col < line.length() && Character.isDigit(line.charAt(col))) {
                    num.append(line.charAt(col));
                }
            }

            if (pos < lines.size() && !num.isEmpty()) {
                values.get(pos).add(Integer.parseInt(num.toString()));
            }
            pos++;
        }

        // Pad incomplete rows
        int padding = operators.getLast() == '+' ? 0 : 1;
        for (List<Integer> row : values) {
            while (row.size() < operators.size()) row.add(padding);
        }
    }

    long findSolution() {
        long sol = 0;
        for (int i = 0; i < operators.size(); i++) {
            final int idx = i;
            boolean isAdd = operators.get(idx) == '+';
            sol += values.stream()
                .mapToLong(row -> row.get(idx))
                .reduce(isAdd ? 0 : 1, isAdd ? Long::sum : (a, b) -> a * b);
        }
        return sol;
    }

	long readAndSolve(String filename) throws IOException {
        List<String> lines = new ArrayList<>(Files.readAllLines(Path.of(filename)));
        String ops = lines.removeLast();
        int maxLen = Math.max(ops.length(), lines.stream().mapToInt(String::length).max().orElse(0));

        long sum = 0;
        List<Long> tmp = new ArrayList<>();

        for (int col = maxLen - 1; col >= 0; col--) {
            char op = col < ops.length() ? ops.charAt(col) : ' ';

            // Build number from digits in this column across all rows
            StringBuilder num = new StringBuilder();
            for (String line : lines) {
                if (col < line.length() && Character.isDigit(line.charAt(col))) {
                    num.append(line.charAt(col));
                }
            }

            if (!num.isEmpty()) {
                tmp.add(Long.parseLong(num.toString()));
            }

            if (op == '+') {
                sum += tmp.stream().mapToLong(Long::longValue).sum();
                tmp.clear();
            } else if (op == '*') {
                sum += tmp.stream().mapToLong(Long::longValue).reduce(1, (a, b) -> a * b);
                tmp.clear();
            }
        }

        return sum;
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        Sol6 s = new Sol6();
        s.readFromFileSecret(s.input);
        System.out.println(s.findSolution());
		System.out.println(s.readAndSolve(s.input));
    }
}