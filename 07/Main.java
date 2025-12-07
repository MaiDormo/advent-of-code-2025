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
        int splitCount = 0; // assumption: all lines are of the same size
        StringBuilder sb = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            
            if (previousLine == null) {
                previousLine = line;
                continue;
            } 
            
            for (int i = 0; i < line.length(); i++) {
                if ((previousLine.charAt(i) == '|' && line.charAt(i) == '.') || 
                    (sb.length() > 0  && sb.charAt(sb.length()-1) == '^')) {
                    sb.append("|");
                } else if (previousLine.charAt(i) == '|' && line.charAt(i) == '^') {
                    sb.deleteCharAt(sb.length() - 1);
                    sb.append("|^");
                    splitCount += 1;  
                } else if (previousLine.charAt(i) == 'S') {
                    sb.append("|");
                } else {
                    sb.append(".");
                }
            }
            
            previousLine = sb.toString();
            // System.out.println(previousLine);
            sb.setLength(0); //clear the content
        }
        reader.close();
        return splitCount;
    }

    long readAndSolveSecret(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line, previousLine = null;
        List<Long> prevDimCounter = new ArrayList<>();
        List<Long> currDimCounter = new ArrayList<>();
        StringBuilder sb = new StringBuilder(); // Only used to track current line structure for next iteration

        while ((line = reader.readLine()) != null) {
            int len = line.length();
            
            // Initialize on first line
            if (previousLine == null) {
                previousLine = line;
                prevDimCounter = new ArrayList<>(Collections.nCopies(len, 0L));
                currDimCounter = new ArrayList<>(Collections.nCopies(len, 0L));
                continue;
            }

            sb.setLength(0);
            
            for (int i = 0; i < len; i++) {
                char prevChar = previousLine.charAt(i);
                char currChar = line.charAt(i);

                if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '^') {
                    sb.append("|");
                    long flow = 0;
                    if (i > 0) flow += prevDimCounter.get(i - 1); 
                    if (prevChar == '|' && currChar == '.') flow += prevDimCounter.get(i); 
                    currDimCounter.set(i, currDimCounter.get(i) + flow);
                } 
                else if (prevChar == '|' && currChar == '.') {
                    sb.append("|");
                    currDimCounter.set(i, currDimCounter.get(i) + prevDimCounter.get(i));
                } 
                else if (prevChar == '|' && currChar == '^') {
                    sb.deleteCharAt(sb.length() - 1); 
                    sb.append("|^");
                    currDimCounter.set(i - 1, currDimCounter.get(i - 1) + prevDimCounter.get(i));
                } 
                else if (prevChar == 'S') {
                    sb.append("|");
                    currDimCounter.set(i, currDimCounter.get(i) + 1L);
                } 
                else {
                    sb.append(".");
                }
            }

            previousLine = sb.toString();
            prevDimCounter = new ArrayList<>(currDimCounter);
            Collections.fill(currDimCounter, 0L);
        }
        reader.close();

        long res = 0;
        for (int i = 0; i < previousLine.length(); i++) {
            if (previousLine.charAt(i) == '|') res += prevDimCounter.get(i);
        }
        return res;
    }

}