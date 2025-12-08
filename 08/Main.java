import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class Main {
    public static void main(String[] args) throws IOException {
        var s = new Sol8();
        s.read("input.txt");
        System.out.println(s.solve());
        System.out.println(s.solveSecret());
    }
}

record Edge(int from, int to, double distance) {}

class Sol8 {
    List<int[]> points;

    void read(String filename) throws IOException {
        points = Files.lines(Path.of(filename))
            .map(line -> Arrays.stream(line.split(","))
                .mapToInt(Integer::parseInt)
                .toArray())
            .toList();
    }

    static class UnionFind {
        int[] parent;
        int[] size;
        
        UnionFind(int n) {
            parent = IntStream.range(0, n).toArray();
            size = IntStream.generate(() -> 1).limit(n).toArray();
        }
        
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }
        
        void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX != rootY) {
                parent[rootX] = rootY;
                size[rootY] += size[rootX];
            }
        }
        
        Collection<Integer> getComponentSizes() {
            return IntStream.range(0, parent.length)
                .boxed()
                .collect(Collectors.toMap(this::find, i -> size[find(i)], Integer::sum))
                .values();
        }
    }

    int solve() {
        var minHeap = buildEdgeHeap();
        var uf = new UnionFind(points.size());
        
        IntStream.range(0, 1000)
            .mapToObj(i -> minHeap.poll())
            .takeWhile(Objects::nonNull)
            .forEach(e -> uf.union(e.from(), e.to()));
        
        return uf.getComponentSizes().stream()
            .sorted(Comparator.reverseOrder())
            .limit(3)
            .reduce(1, (a, b) -> a * b);
    }

    long solveSecret() {
        var minHeap = buildEdgeHeap();
        var uf = new UnionFind(points.size());
        
        while (!minHeap.isEmpty()) {
            var e = minHeap.poll();
            uf.union(e.from(), e.to());
            if (uf.getComponentSizes().size() == 1) {
                return (long) points.get(e.from())[0] * points.get(e.to())[0];
            }
        }
        return 0;
    }
    
    private PriorityQueue<Edge> buildEdgeHeap() {
        var minHeap = new PriorityQueue<Edge>(Comparator.comparingDouble(Edge::distance));
        
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                var pI = points.get(i);
                var pJ = points.get(j);
                var distance = Math.sqrt(
                    Math.pow(pJ[0] - pI[0], 2) + 
                    Math.pow(pJ[1] - pI[1], 2) + 
                    Math.pow(pJ[2] - pI[2], 2)
                );
                minHeap.add(new Edge(i, j, distance));
            }
        }
        return minHeap;
    }
}

