import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class Main {
    private static final String INPUT_FILE = "input.txt";

    public static void main(String[] args) {
        GraphPathFinder graph = new GraphPathFinder();
        
        // 1. Load the graph
        try {
            graph.loadFromFile(INPUT_FILE);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }

        // 2. Define the specific nodes for the problem
        String start = "svr";
        String end = "out";
        String mid1 = "dac";
        String mid2 = "fft";

        // 3. Calculate and Print
        long totalPaths = calculateConstrainedPaths(graph, start, end, mid1, mid2);
        System.out.println("Total constrained paths: " + totalPaths);
    }

    /**
     * Calculates sum of paths: Start -> (Mid1 & Mid2 in any order) -> End
     */
    private static long calculateConstrainedPaths(GraphPathFinder graph, String start, String end, String mid1, String mid2) {
        // Path 1: start -> mid1 -> mid2 -> end
        long p1_segment1 = graph.countPaths(start, mid1);
        long p1_segment2 = graph.countPaths(mid1, mid2);
        long p1_segment3 = graph.countPaths(mid2, end);
        long pathViaMid1First = p1_segment1 * p1_segment2 * p1_segment3;

        // Path 2: start -> mid2 -> mid1 -> end
        long p2_segment1 = graph.countPaths(start, mid2);
        long p2_segment2 = graph.countPaths(mid2, mid1);
        long p2_segment3 = graph.countPaths(mid1, end);
        long pathViaMid2First = p2_segment1 * p2_segment2 * p2_segment3;

        System.out.println("\n=== Constrained Paths Report ===");
        System.out.printf("Path 1 (%s -> %s -> %s -> %s): %d\n", start, mid1, mid2, end, pathViaMid1First);
        System.out.printf("Path 2 (%s -> %s -> %s -> %s): %d\n", start, mid2, mid1, end, pathViaMid2First);
        
        return pathViaMid1First + pathViaMid2First;
    }
}

class GraphPathFinder {
    private final Map<String, List<String>> adjacencyList = new HashMap<>();
    private final Map<String, Long> memo = new HashMap<>();

    /**
     * Parses the input file and builds the adjacency list.
     */
    public void loadFromFile(String filename) throws IOException {
        try (Stream<String> lines = Files.lines(Path.of(filename))) {
            lines.filter(line -> !line.isBlank())
                 .forEach(this::parseLine);
        }
    }

    private void parseLine(String line) {
        String[] mainParts = line.split(":", 2);
        String source = mainParts[0].trim();
        String[] targets = mainParts[1].trim().split("\\s+");
        
        adjacencyList.computeIfAbsent(source, k -> new ArrayList<>())
                     .addAll(Arrays.asList(targets));
    }

    /**
     * Public interface to count paths between two nodes using DFS.
     */
    public long countPaths(String start, String end) {
        if (!adjacencyList.containsKey(start)) {
            return 0L; // Start node doesn't exist in graph
        }
        
        memo.clear(); 
        return dfs(start, end);
    }

    private long dfs(String current, String target) {
        if (current.equals(target)) return 1L;
        if (memo.containsKey(current)) return memo.get(current);

        long totalPaths = 0;
        List<String> neighbors = adjacencyList.getOrDefault(current, Collections.emptyList());
        
        for (String neighbor : neighbors) {
            totalPaths += dfs(neighbor, target);
        }

        memo.put(current, totalPaths);
        return totalPaths;
    }
}