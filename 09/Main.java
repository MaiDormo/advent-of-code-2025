import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        Sol9 s = new Sol9();
        s.read("input.txt");
        System.out.println(s.sol());
    }
}

record Vertex(int x, int y) {}

/**
 * Simplified solution for axis-aligned polygons (no diagonal edges).
 */
class Sol9 {
    List<Vertex> vertices = new ArrayList<>();

    void read(String filename) throws IOException {
        try (var lines = Files.lines(Path.of(filename))) {
            vertices = lines.map(line -> {
                var parts = line.split(",");
                return new Vertex(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            }).toList();
        }
    }

    Long sol() {
        long res = 0;
        for (int i = 0; i < vertices.size(); i++) {
            var v1 = vertices.get(i);
            for (int j = i + 1; j < vertices.size(); j++) {
                var v2 = vertices.get(j);

                int xMin = Math.min(v1.x(), v2.x());
                int xMax = Math.max(v1.x(), v2.x());
                int yMin = Math.min(v1.y(), v2.y());
                int yMax = Math.max(v1.y(), v2.y());

                var p1 = new Vertex(xMin, yMin);
                var p2 = new Vertex(xMax, yMin);
                var p3 = new Vertex(xMin, yMax);
                var p4 = new Vertex(xMax, yMax);

                if (isPointInsidePolygon(p1) &&
                    isPointInsidePolygon(p2) &&
                    isPointInsidePolygon(p3) &&
                    isPointInsidePolygon(p4) &&
                    !rectangleIntersectsPolygonEdge(p1, p2, p3, p4)) {
                    long b = (long) xMax - xMin + 1;
                    long h = (long) yMax - yMin + 1;
                    res = Math.max(res, b * h);
                }
            }
        }
        return res;
    }

    private boolean isPointInsidePolygon(Vertex point) {
        boolean inside = false;
        int len = vertices.size();
        for (int i = 0; i < len; i++) {
            var vI = vertices.get(i);
            var vJ = vertices.get((i + 1) % len);

            // On boundary check (simplified for axis-aligned edges)
            if (isPointOnSegment(point, vI, vJ)) {
                return true;
            }

            // Ray casting for vertical edges only (horizontal edges can't cross horizontal ray)
            if (vI.x() == vJ.x()) {  // Vertical edge
                if ((vI.y() > point.y()) != (vJ.y() > point.y())) {
                    if (point.x() < vI.x()) {
                        inside = !inside;
                    }
                }
            }
        }
        return inside;
    }

    // Simplified: just bounding box check for axis-aligned segments
    private boolean isPointOnSegment(Vertex p, Vertex i, Vertex j) {
        return Math.min(i.x(), j.x()) <= p.x() && p.x() <= Math.max(i.x(), j.x()) &&
               Math.min(i.y(), j.y()) <= p.y() && p.y() <= Math.max(i.y(), j.y());
    }

    // Simplified: axis-aligned segment intersection
    private boolean doSegmentsIntersect(Vertex a, Vertex b, Vertex c, Vertex d) {
        boolean abHorizontal = (a.y() == b.y());
        boolean cdHorizontal = (c.y() == d.y());

        // Parallel segments don't strictly cross
        if (abHorizontal == cdHorizontal) {
            return false;
        }

        if (abHorizontal) {
            int xCross = c.x(), yCross = a.y();
            return Math.min(a.x(), b.x()) < xCross && xCross < Math.max(a.x(), b.x()) &&
                   Math.min(c.y(), d.y()) < yCross && yCross < Math.max(c.y(), d.y());
        } else {
            int xCross = a.x(), yCross = c.y();
            return Math.min(c.x(), d.x()) < xCross && xCross < Math.max(c.x(), d.x()) &&
                   Math.min(a.y(), b.y()) < yCross && yCross < Math.max(a.y(), b.y());
        }
    }

    private boolean rectangleIntersectsPolygonEdge(Vertex p1, Vertex p2, Vertex p3, Vertex p4) {
        Vertex[][] rectEdges = {{p1, p2}, {p2, p4}, {p4, p3}, {p3, p1}};
        for (var edge : rectEdges) {
            for (int i = 0; i < vertices.size(); i++) {
                var pStart = vertices.get(i);
                var pEnd = vertices.get((i + 1) % vertices.size());
                if (doSegmentsIntersect(edge[0], edge[1], pStart, pEnd)) {
                    return true;
                }
            }
        }
        return false;
    }
}



