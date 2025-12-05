import bisect

def merge_intervals(intervals: list[list[int]]) -> list[list[int]]:
    merged = []
    for interval in intervals:
        if not merged or merged[-1][1] < interval[0]:
           merged.append(interval)
        else:
           merged[-1][1] = max(merged[-1][1], interval[1]) 
    return merged
    

def count_inside_interval(intervals: list[list[int]], items: list[int]) -> int:
    res = 0
    for item in items:
        hi = len(intervals)-1
        lo = 0
        mid = 0
        while lo <= hi:
            mid = (hi + lo) // 2
            if intervals[mid][0] <= item <= intervals[mid][1]:
                break
            elif item >= intervals[mid][1]:
                lo = mid + 1
            else:
                hi = mid - 1
        # print(intervals[mid])
        if intervals[mid][0] <= item <= intervals[mid][1]:
            res += 1
    return res
    
def count_all_valids(intervals: list[list[int]]) -> int:
    res = 0
    for interval in intervals:
        res += interval[1] - interval[0] + 1
    return res


def main():
    filename = "input.txt"
    intervals = []
    items = []
    switch = False
    with open(filename, "r") as file:
        for line in file:
            data = line.strip()
            if len(data) == 0:
                switch = True
                continue
            
            if switch:
                items.append(int(data))
            else:
                range = data.split("-")
                start, end = int(range[0]), int(range[1])
                intervals.append([start,end])
    

    merged = merge_intervals(sorted(intervals, key=lambda x: x[0]))
    print(count_inside_interval(merged,items))
    print(count_all_valids(merged))
    
    
    
if __name__ == "__main__":
    main()