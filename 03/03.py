import sys

def get_max_subsequence_sum(data: list[str], length: int) -> int:
    """
    Calculates the sum of the largest subsequences of a specific length
    for each line in the input.
    """
    total_res = 0
    
    for line in data:
        line = line.strip()
        if not line:
            continue
            
        n = len(line)
        # If line is shorter than required length, skip or handle error
        if n < length:
            continue

        stack = []
        # Calculate how many chars we can theoretically skip and still form the result
        # limit = n - length 
        
        for i, char in enumerate(line):
            # Remaining characters in input including current one
            remaining_in_input = n - i
            
            # Monotonic Stack Logic:
            # While stack has items, AND current char is bigger than top of stack,
            # AND we have enough remaining characters to fill the stack back up to 'length'
            while stack and char > stack[-1] and (len(stack) - 1 + remaining_in_input >= length):
                stack.pop()
            
            if len(stack) < length:
                stack.append(char)
        
        # Join the characters in the stack to form the number
        total_res += int("".join(stack))
        
    return total_res

def find_joltage(input_lines: list[str]) -> int:
    """Finds largest subsequence of length 2."""
    return get_max_subsequence_sum(input_lines, 2)

def find_larger_joltage(input_lines: list[str]) -> int:
    """Finds largest subsequence of length 12."""
    return get_max_subsequence_sum(input_lines, 12)

def main():
    filename = "input.txt"
    try:
        with open(filename, "r") as file:
            # Read all lines
            input_data = file.readlines()
            
            print(f"Joltage (len 2): {find_joltage(input_data)}")
            print(f"Larger Joltage (len 12): {find_larger_joltage(input_data)}")
            
    except FileNotFoundError:
        print(f"Error: {filename} not found.")

if __name__ == "__main__":
    main()
