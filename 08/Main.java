import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.IntStream;

// 1. Use Records for concise data carriers
record Point(int x, int y, int z) {
    double distance(Point p) {
        return Math.sqrt(Math.pow(x - p.x, 2) + Math.pow(y - p.y, 2) + Math.pow(z - p.z, 2));
    }
}

record Edge(int u, int v, double weight) implements Comparable<Edge> {
    @Override
    public int compareTo(Edge other) {
        return Double.compare(this.weight, other.weight);
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        var s = new Sol8();
        s.read("input.txt");
        System.out.println(s.solve());
        System.out.println(s.solveSecret());
    }
}

class Sol8 {
    private List<Point> points;

    void read(String filename) throws IOException {
        // 2. Use Files.lines() and Streams for clean parsing
        try (var lines = Files.lines(Path.of(filename))) {
            points = lines.map(line -> {
                var p = Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
                return new Point(p[0], p[1], p[2]);
            }).toList();
        }
    }

    // Helper to avoid duplicating distance logic
    private PriorityQueue<Edge> getSortedEdges() {
        var pq = new PriorityQueue<Edge>();
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                pq.add(new Edge(i, j, points.get(i).distance(points.get(j))));
            }
        }
        return pq;
    }

    int solve() {
        var uf = new UnionFind(points.size());
        var edges = getSortedEdges();

        // Process only the top 1000 shortest edges
        for (int i = 0; i < 1000 && !edges.isEmpty(); i++) {
            var e = edges.poll();
            uf.union(e.u(), e.v());
        }

        // 3. Functional reduction to multiply top 3 component sizes
        return uf.getSizes().stream()
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .reduce(1, (a, b) -> a * b);
    }

    long solveSecret() {
        var uf = new UnionFind(points.size());
        var edges = getSortedEdges();

        while (!edges.isEmpty()) {
            var e = edges.poll();
            // 4. Use internal count for O(1) check
            if (uf.union(e.u(), e.v()) && uf.count == 1) {
                return (long) points.get(e.u()).x() * points.get(e.v()).x();
            }
        }
        return 0;
    }

    static class UnionFind {
        private final int[] parent;
        private final int[] size;
        int count; // Tracks number of components

        UnionFind(int n) {
            this.parent = IntStream.range(0, n).toArray();
            this.size = IntStream.range(0, n).map(i -> 1).toArray();
            this.count = n;
        }

        int find(int i) {
            if (parent[i] != i) parent[i] = find(parent[i]);
            return parent[i];
        }

        boolean union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
                count--; 
                return true;
            }
            return false;
        }

        Collection<Integer> getSizes() {
            var map = new HashMap<Integer, Integer>();
            for (int i = 0; i < parent.length; i++) {
                int root = find(i);
                map.put(root, size[root]);
            }
            return map.values();
        }
    }
}