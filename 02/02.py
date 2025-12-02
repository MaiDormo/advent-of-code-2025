def find_invalid_ids(input: list[str]) -> int:
    res = 0
    for val in input:
       interval = val.split("-")
       start,end = int(interval[0]),int(interval[1])
       for i in range(start,end+1):
            if len(str(i)) % 2 != 0:
                continue
            tmp = str(i)
            mid = len(tmp) // 2
            if tmp[:mid] == tmp[mid:]:
                res += i 
    return res
    
def find_invalid_ids_secret(input: list[str]) -> int:
    res = 0
    for val in input:
        interval = val.split("-")
        start,end = int(interval[0]), int(interval[1])
        for i in range(start,end+1):
            tmp: str = str(i)
            mid = len(tmp) // 2
            split = 1
            # i want to check all possible substrings that arrive at mid,
            # becasue after that we cannot have duplicates
            while split <= mid:
                if len(tmp) % split == 0 and tmp.count(tmp[:split],0,len(tmp)) == (len(tmp) // split):
                    res += i
                    break
                split += 1
                    
    return res



def main():
    filename = "input.txt"
    with open(filename, "r") as file:
        line: str= file.readlines()[0]
        input = line.split(",")
        # print(find_invalid_ids(input))
        print(find_invalid_ids_secret(input))
        

if __name__ == "__main__":
    main()
        
    