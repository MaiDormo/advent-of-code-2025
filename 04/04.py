def count_rolls_of_paper(input: list[list[str]]) -> list[tuple[int, int]]:
    res: list[tuple[int, int]] = []
    pos = [(-1,-1),(-1,0),(0,-1),(1,0),(0,1),(-1,1),(1,-1),(1,1)]
    for i in range(len(input)):
        for j in range(len(input[0])):
            #check if around the forklift we can have rolls of paper
            if input[i][j] != '@':
                continue
            nRolls = 0
            # print(f"initial_pos {i,j}")
            for x,y in pos:
                # print(f"chechked_pos {i+x,j+y}")
                if isContained(i,j,x,y,len(input),len(input[0])) and input[i+x][j+y] == "@":
                    # print(f"found roll")
                    nRolls += 1

            if nRolls < 4:
                res.append((i,j))
    return res 
                    
def isContained(i: int, j: int, x: int, y: int, s_i: int, s_r: int) -> bool:
    return 0 <= (i + x) < s_i and 0 <= (j + y) < s_r
    



def main():
    filename = "input.txt"
    try:
        with open(filename, "r") as file:
            # Read all lines
            input_data = file.readlines()
            input_data = [list(line.strip()) for line in input_data]

            
            print(f"Rolls of paper: {len(count_rolls_of_paper(input_data))}")
           
            # for the secret version
            res = 0
            while (True):
                positions = count_rolls_of_paper(input_data)
                if len(positions) == 0:
                    break
                res += len(positions)
                
                for i,j in positions:
                    input_data[i][j] = "."
                    
            print(f"Rolls of paper removable for secret: {res}")       
            
            
    except FileNotFoundError:
        print(f"Error: {filename} not found.")

if __name__ == "__main__":
    main()
