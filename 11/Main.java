import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;


public class Main {
    static String INPUT = "input.txt";
    static String TEST  = "test.txt";
	static String TEST2 = "test2.txt";

    public static void main(String[] args) {
	sol10 s = new sol10();
	s.read(INPUT);
	// s.read(TEST2);
	// System.out.println(s.sumOfPaths("you","out"));	
	System.out.println(s.sumOfPathsConstrained());
    }
}

class sol10 {

    // define classes
    private final Map<String, List<String>> graph = new HashMap<>();
    private final Map<String, Long> memo = new HashMap<>();

    void read(String filename) {
        try (Stream<String> lines = Files.lines(Path.of(filename))) {
            lines.filter(line -> !line.isBlank()).forEach(line -> parseLine(line));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

	private void parseLine(String line) {
		String[] mainParts = line.split(":",2);
		String source = mainParts[0].trim();
		List<String> neighbors = graph.computeIfAbsent(source, k -> new ArrayList<>());
		String[] targetNodes = mainParts[1].trim().split(" ");
		Collections.addAll(neighbors,targetNodes);
	}

	long sumOfPaths(String start, String end) {
        memo.clear(); // Clear cache for new query
        return dfsCount(start, end);
    }

    private long dfsCount(String current, String target) {
        if (current.equals(target)) return 1L;
        if (memo.containsKey(current)) return memo.get(current);

        long total = 0;
        for (String neighbor : graph.getOrDefault(current, Collections.emptyList())) {
            total += dfsCount(neighbor, target);
        }
        
        memo.put(current, total);
        return total;
    }

	//we want to sum all paths from svr to out,
	//that passes through both DAC and FFT (in any order)
	long sumOfPathsConstrained() {
	    // Path 1: svr -> fft -> dac -> out
        long p1_1 = sumOfPaths("svr", "fft");
        long p1_2 = sumOfPaths("fft", "dac");
        long p1_3 = sumOfPaths("dac", "out");
        long path1 = p1_1 * p1_2 * p1_3;

        // Path 2: svr -> dac -> fft -> out
        long p2_1 = sumOfPaths("svr", "dac");
        long p2_2 = sumOfPaths("dac", "fft");
        long p2_3 = sumOfPaths("fft", "out");
        long path2 = p2_1 * p2_2 * p2_3;

        long total = path1 + path2;

        System.out.println("\n=== Constrained Paths ===");
        System.out.println("Path 1 (svr → fft → dac → out): " + p1_1 + " × " + p1_2 + " × " + p1_3 + " = " + path1);
        System.out.println("Path 2 (svr → dac → fft → out): " + p2_1 + " × " + p2_2 + " × " + p2_3 + " = " + path2);
        System.out.println("Total: " + path1 + " + " + path2 + " = " + total);

	    return total;
	}



}
