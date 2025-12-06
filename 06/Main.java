import java.io.*;
import java.util.*;

class Sol6 {
    List<List<Integer>> values = new ArrayList<>();
    List<Character> operators = new ArrayList<>();
    String testInput = "test_input.txt";
    String input = "input.txt";

    void readFromFile(String filename) {
        try (var reader = new BufferedReader(new FileReader(filename))) {
            String line;
            int index = 0;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.strip().split(" ");
                tokens = Arrays.stream(tokens).filter(s -> !s.isEmpty()).toArray(String[]::new);
                
                if (!Character.isDigit(tokens[0].charAt(0))) {
                    for (var s : tokens) operators.add(s.charAt(0));
                } else {
                    values.add(new ArrayList<>());
                    for (var s : tokens) values.get(index).add(Integer.parseInt(s));
                    index++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void readFromFileSecret(String filename) {
        try (var reader = new BufferedReader(new FileReader(filename))) {
            List<String> lines = reader.lines().toList();
            int maxLen = lines.stream().mapToInt(String::length).max().orElse(0);
            int numRows = lines.size() - 1;
            String lastLine = lines.getLast();

            for (int i = 0; i < numRows; i++) values.add(new ArrayList<>());

            int pos = 0;
            for (int col = 0; col < maxLen; col++) {
                if (col < lastLine.length() && (lastLine.charAt(col) == '*' || lastLine.charAt(col) == '+')) {
                    int padding = operators.isEmpty() ? 0 : (operators.getLast() == '+' ? 0 : 1);
                    for (int k = pos - 1; k >= 0 && k < numRows; k++) values.get(k).add(padding);
                    operators.add(lastLine.charAt(col));
                    pos = 0;
                }

                StringBuilder num = new StringBuilder();
                for (int row = 0; row < numRows; row++) {
                    char ch = col < lines.get(row).length() ? lines.get(row).charAt(col) : ' ';
                    if (Character.isDigit(ch)) num.append(ch);
                }

                if (pos < numRows && !num.isEmpty()) values.get(pos).add(Integer.parseInt(num.toString()));
                pos++;
            }

            // Pad incomplete rows
            int padding = operators.getLast() == '+' ? 0 : 1;
            for (int i = 0; i < numRows; i++) {
                if (values.get(i).size() != operators.size()) values.get(i).add(padding);
            }
			
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    long findSolution() {
        long sol = 0;
        for (int i = 0; i < operators.size(); i++) {
            final int idx = i;
            if (operators.get(i) == '+') {
                sol += values.stream().mapToLong(row -> row.get(idx)).sum();
            } else {
                sol += values.stream().mapToLong(row -> row.get(idx)).reduce(1, (a, b) -> a * b);
            }
        }
        return sol;
    }
}

public class Main {
    public static void main(String[] args) {
        Sol6 s = new Sol6();
        s.readFromFileSecret(s.input);
        System.out.println(s.findSolution());
    }
}
