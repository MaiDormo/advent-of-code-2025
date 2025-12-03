def count_zeros_normal(input: list[str]) -> int:
    pos, res = 50, 0
    for comb in input:
        direction, amount = comb[0], int(comb[1:])
        sign = 1 if direction == "R" else -1
        
        pos = (pos + sign * amount) % 100
        
        if pos == 0:
            res += 1
    return res


def count_zeros_secret(input: list[str]) -> int:
    pos, res = 50, 0
    for comb in input:
        direction, amount = comb[0], int(comb[1:])

        res += amount // 100
        amount %= 100

        if direction == "R":
            if pos != 0 and (pos + amount) >= 100:
                res += 1
            pos = (pos + amount) % 100
        else:
            if pos != 0 and (pos - amount) <= 0:
                res += 1
            pos = (pos - amount) % 100

    return res


def main():
    filename = "input.txt"
    with open(filename, "r") as file:
        input = file.readlines()

        # normal star
        print(count_zeros_normal(input))
        print(
            count_zeros_normal(
                ["L68", "L30", "R48", "L5", "R60", "L55", "L1", "L99", "R14", "L82"]
            )
        )

        # hidden star
        print(count_zeros_secret(input))
        print(
            count_zeros_secret(
                ["L68", "L30", "R48", "L5", "R60", "L55", "L1", "L99", "R14", "L82"]
            )
        )
        # print(count_zeros_secret(["R140","R50","L750"]))


if __name__ == "__main__":
    main()
