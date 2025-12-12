import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;

public class Main {
    static final int PRESENT_SIZE = 3;

    public static void main(String[] args) throws IOException {
        String content = Files.readString(Path.of("input.txt"));
        String[] blocks = content.split("\n\n");
        
        // The last block contains the regions
        String regionBlock = blocks[blocks.length - 1];

        long count = Arrays.stream(regionBlock.split("\n"))
            .filter(line -> !line.isBlank())
            .map(Main::parseRegion)
            .filter(Main::isPossible)
            .count();

        System.out.println(count);
    }

    record Region(int width, int height, int totalPresentsNeeded) {}

    static Region parseRegion(String line) {
        // Line format: "10x10: 1 2 3"
        String[] parts = line.split(": ");
        String[] dims = parts[0].split("x");
        
        int w = Integer.parseInt(dims[0]);
        int h = Integer.parseInt(dims[1]);
        
        int sum = Arrays.stream(parts[1].split(" "))
                        .mapToInt(Integer::parseInt)
                        .sum();

        return new Region(w, h, sum);
    }

    static boolean isPossible(Region r) {
        // Calculate max capacity of 3x3 grids and compare to sum of needed presents
        int capacity = (r.width() / PRESENT_SIZE) * (r.height() / PRESENT_SIZE);
        return capacity >= r.totalPresentsNeeded();
    }
}