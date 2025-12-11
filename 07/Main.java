import java.io.*;
import java.util.*;

public class Main {
    public static void main(String args[]) throws IOException{
        String INPUT = "input.txt";
        String TEST = "test_input.txt";
        Sol7 s = new Sol7();
        System.out.println(s.readAndSolve(INPUT));
        System.out.println(s.readAndSolveSecret(INPUT));
    }    
}

class Sol7 {

    int readAndSolve(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line, previousLine = null;
        int splitCount = 0;
        StringBuilder sb = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            if (previousLine == null) {
                previousLine = line;
                continue;
            }
            
            sb.setLength(0);
            for (int i = 0; i < line.length(); i++) {
                char prev = previousLine.charAt(i);
                char curr = line.charAt(i);
                boolean rightOfSplit = sb.length() > 0 && sb.charAt(sb.length() - 1) == '^';
                
                if (prev == '|' && curr == '^') {
                    sb.deleteCharAt(sb.length() - 1);
                    sb.append("|^");
                    splitCount++;
                } else if ((prev == '|' && curr == '.') || prev == 'S' || rightOfSplit) {
                    sb.append("|");
                } else {
                    sb.append(".");
                }
            }
            
            previousLine = sb.toString();
        }
        reader.close();
        return splitCount;
    }

    long readAndSolveSecret(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line, previousLine = null;
        List<Long> prev = new ArrayList<>();
        List<Long> curr = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            if (previousLine == null) {
                previousLine = line;
                int len = line.length();
                prev = new ArrayList<>(Collections.nCopies(len, 0L));
                curr = new ArrayList<>(Collections.nCopies(len, 0L));
                continue;
            }

            sb.setLength(0);
            
            for (int i = 0; i < line.length(); i++) {
                char prevChar = previousLine.charAt(i);
                char currChar = line.charAt(i);
                boolean rightOfSplit = sb.length() > 0 && sb.charAt(sb.length() - 1) == '^';

                if (rightOfSplit) {
                    sb.append("|");
                    long flow = (i > 0 ? prev.get(i - 1) : 0);
                    if (prevChar == '|' && currChar == '.') flow += prev.get(i);
                    curr.set(i, curr.get(i) + flow);
                } 
                else if (prevChar == '|' && currChar == '.') {
                    sb.append("|");
                    curr.set(i, curr.get(i) + prev.get(i));
                } 
                else if (prevChar == '|' && currChar == '^') {
                    sb.deleteCharAt(sb.length() - 1);
                    sb.append("|^");
                    curr.set(i - 1, curr.get(i - 1) + prev.get(i));
                } 
                else if (prevChar == 'S') {
                    sb.append("|");
                    curr.set(i, curr.get(i) + 1L);
                } 
                else {
                    sb.append(".");
                }
            }

            previousLine = sb.toString();
            prev = new ArrayList<>(curr);
            Collections.fill(curr, 0L);
        }
        reader.close();

        return prev.stream().mapToLong(Long::longValue).sum();
    }
}