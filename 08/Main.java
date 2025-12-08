import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.IntStream;

record Point(int x, int y, int z) {
    // Optimization 1: Return squared distance to avoid expensive Math.sqrt
    long distSq(Point p) {
        long dx = x - p.x;
        long dy = y - p.y;
        long dz = z - p.z;
        // Optimization 2: Use simple multiplication instead of Math.pow
        return dx * dx + dy * dy + dz * dz; 
    }
}

// Store squared weight (long) to maintain precision without floating point math
record Edge(int u, int v, long weightSq) implements Comparable<Edge> {
    @Override
    public int compareTo(Edge other) {
        return Long.compare(this.weightSq, other.weightSq);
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
        try (var lines = Files.lines(Path.of(filename))) {
            points = lines.map(line -> {
                // Fast manual parsing could be even faster here, but stream is clean
                var p = Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
                return new Point(p[0], p[1], p[2]);
            }).toList();
        }
    }

    private PriorityQueue<Edge> getSortedEdges() {
        // Optimization: Pre-sizing the collection helps slightly
        int n = points.size();
        var pq = new PriorityQueue<Edge>(n * 10); // Heuristic initial size
        
        for (int i = 0; i < n; i++) {
            Point p1 = points.get(i);
            for (int j = i + 1; j < n; j++) {
                // Optimization: Pass calculated squared distance directly
                pq.add(new Edge(i, j, p1.distSq(points.get(j))));
            }
        }
        return pq;
    }

    int solve() {
        var uf = new UnionFind(points.size());
        var edges = getSortedEdges();

        // The logic remains the same, just using squared weights which preserves order
        for (int i = 0; i < 1000 && !edges.isEmpty(); i++) {
            var e = edges.poll();
            uf.union(e.u(), e.v());
        }

        return uf.getSizes().stream()
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .reduce(1, (a, b) -> a * b);
    }

    long solveSecret() {
        var uf = new UnionFind(points.size());
        var edges = getSortedEdges();
        int n = points.size();

        while (!edges.isEmpty()) {
            var e = edges.poll();
            // Union returns true if a merge happened
            if (uf.union(e.u(), e.v())) {
                // Optimization: Stop immediately when the graph becomes fully connected
                if (uf.count == 1) {
                    return (long) points.get(e.u()).x() * points.get(e.v()).x();
                }
            }
        }
        return 0;
    }

    static class UnionFind {
        private final int[] parent;
        private final int[] size;
        int count;

        UnionFind(int n) {
            this.parent = IntStream.range(0, n).toArray();
            this.size = IntStream.range(0, n).map(i -> 1).toArray();
            this.count = n;
        }

        int find(int i) {
            // Optimization: Iterative path compression is slightly safer against stack overflow
            int root = i;
            while (root != parent[root]) {
                root = parent[root];
            }
            // Path compression step
            int curr = i;
            while (curr != root) {
                int next = parent[curr];
                parent[curr] = root;
                curr = next;
            }
            return root;
        }

        boolean union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                // Optimization: Union by size (attach smaller tree to larger tree)
                if (size[rootI] < size[rootJ]) {
                    parent[rootI] = rootJ;
                    size[rootJ] += size[rootI];
                } else {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                }
                count--;
                return true;
            }
            return false;
        }

        Collection<Integer> getSizes() {
            var map = new HashMap<Integer, Integer>();
            for (int i = 0; i < parent.length; i++) {
                int root = find(i);
                map.put(root, size[root]); // Only root nodes hold the correct size
            }
            return map.values();
        }
    }
}