def count_rolls_of_paper(grid: list[list[str]]) -> list[tuple[int, int]]:
    """Find all '@' positions with fewer than 4 adjacent '@' neighbors."""
    if not grid or not grid[0]:
        return []
    
    rows, cols = len(grid), len(grid[0])
    directions = [(-1, -1), (-1, 0), (-1, 1),
                  ( 0, -1),          ( 0, 1),
                  ( 1, -1), ( 1, 0), ( 1, 1)]
    
    def count_neighbors(row: int, col: int) -> int:
        """Count adjacent '@' symbols around a position."""
        count = 0
        for dx, dy in directions:
            nx, ny = row + dx, col + dy
            if 0 <= nx < rows and 0 <= ny < cols and grid[nx][ny] == '@':
                count += 1
        return count
    
    result = []
    for i in range(rows):
        for j in range(cols):
            if grid[i][j] == '@' and count_neighbors(i, j) < 4:
                result.append((i, j))
    
    return result
    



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
