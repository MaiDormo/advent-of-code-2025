def find_joltage(input: list[str]) -> int:
    res = 0
    for bank in input:
        f,s = int(bank[0]), int(bank[1])
        for i in range(2,len(bank)):
            if bank[i] == '\n':
                continue
            digit = int(bank[i])
            # if the battery found is above the first one
            if digit > f:
                # check if we are at the last, in this case change only prev
                if i == (len(bank)-2): # -2 to count also null character string
                    if s < digit:
                        s = digit
                # if normal, just reset the first and check for the second
                else:
                    f = digit
                    s = 0
            else:
                # found a better second digit change it
                if digit > s:
                    s = digit
            
        res += int(''.join([str(f),str(s)]))
    return res
    

def find_larger_joltage(input: list[str]) -> int:
    res = 0
    for bank in input:
        joltage = [0] * 12
        for i in range(len(bank)):
            if (bank[i]) == "\n":
                continue
            digit = int(bank[i])
            j = 0
            while j < len(joltage):
                if len(joltage)-j >= len(bank)-i:
                    # print(f"{len(joltage)-j} {len(bank)-i}")
                    j += 1
                    continue
                    
                if joltage[j] < digit:
                    # print(f"changing {j} from val {joltage[j]} to {digit}")
                    #reset the one after
                    joltage[j] = digit
                    reset = j+1
                    while reset < len(joltage):
                       joltage[reset] = 0
                       reset += 1
                    # print(joltage)
                    break
                j += 1 
        res += int(''.join([str(i) for i in joltage]))
    return res
    


def main():
    filename = "input.txt"
    with open(filename, "r") as file:
        input = file.readlines()
        # print(find_joltage(input))
        print(find_larger_joltage(input))


if __name__ == "__main__":
    main()

