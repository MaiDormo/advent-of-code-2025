import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class sol5 {
    record Interval(long start, long end) {}

    static List<Interval> mergeIntervals(List<Interval> intervals) {
        List<Interval> merged = new ArrayList<>();
        for (var interval : intervals) {
            if (merged.isEmpty() || merged.getLast().end() < interval.start()) {
                merged.add(interval);
            } else {
                Interval last = merged.removeLast();
                merged.add(new Interval(last.start(), Math.max(last.end(), interval.end())));
            }
        }
        return merged;
    }

    static long countInsideInterval(List<Interval> intervals, List<Long> items) {
        long res = 0;
        for (long item : items) {
            int lo = 0, hi = intervals.size() - 1, mid = 0;
            while (lo <= hi) {
                mid = (lo + hi) / 2;
                Interval curr = intervals.get(mid);
                if (curr.start() <= item && item <= curr.end()) {
                    break;
                } else if (item >= curr.end()) {
                    lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            }
            Interval found = intervals.get(mid);
            if (found.start() <= item && item <= found.end()) {
                res++;
            }
        }
        return res;
    }

    static long countAllValids(List<Interval> intervals) {
        return intervals.stream()
                .mapToLong(i -> i.end() - i.start() + 1)
                .sum();
    }

    public static void main(String[] args) {
        List<Interval> intervals = new ArrayList<>();
        List<Long> items = new ArrayList<>();
        boolean isItem = false;

        try (var reader = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) {
                    isItem = true;
                    continue;
                }

                if (isItem) {
                    items.add(Long.parseLong(line));
                } else {
                    String[] parts = line.split("-");
                    intervals.add(new Interval(
                        Long.parseLong(parts[0]),
                        Long.parseLong(parts[1])
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        intervals.sort(Comparator.comparingLong(Interval::start));
        List<Interval> merged = mergeIntervals(intervals);
        
        System.out.println(countInsideInterval(merged, items));
        System.out.println(countAllValids(merged));
    }
}