import com.google.ortools.Loader;
import com.google.ortools.linearsolver.MPConstraint;
import com.google.ortools.linearsolver.MPObjective;
import com.google.ortools.linearsolver.MPSolver;
import com.google.ortools.linearsolver.MPVariable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.*;

public class Main {
    public static void main(String[] args) {
        Sol10 solver = new Sol10();
        // solver.read("test.txt"); // Optional Part 1
        
        solver.readSecret("input.txt");
        System.out.println("Total Cost: " + solver.solveSecret());
    }
}

// ==================== DATA STRUCTURES ====================

// Part 1: Boolean state machine
record Machine(
    List<Boolean> initialState,
    List<Boolean> targetState,
    List<List<Boolean>> actions,
    List<Integer> joltage
) {}

// Part 2: Integer equation system
record MachineSecret(
    List<Boolean> initialState,
    List<Integer> targetState,
    List<List<Integer>> actions,  // Each action is a 0/1 vector
    List<Integer> joltage         // Target values to reach
) {}

class Sol10 {
    private List<Machine> machines = new ArrayList<>();
    private List<MachineSecret> machinesSecret = new ArrayList<>();

    // Static block to load native libraries once
    static {
        Loader.loadNativeLibraries();
    }

    // ==================== FILE READING ====================

    void read(String filename) {
        try (Stream<String> lines = Files.lines(Path.of(filename))) {
            machines = lines.map(this::parseMachine).toList();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void readSecret(String filename) {
        try (Stream<String> lines = Files.lines(Path.of(filename))) {
            machinesSecret = lines.map(this::parseMachineSecret).toList();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==================== PARSING LOGIC ====================

    private Machine parseMachine(String line) {
        List<Boolean> initial = new ArrayList<>();
        List<List<Boolean>> actions = new ArrayList<>();
        List<Integer> joltage = new ArrayList<>();

        for (String token : line.split(" ")) {
            if (token.startsWith("[")) {
                initial = parseStateFromBrackets(token);
            } else if (token.startsWith("(")) {
                actions.add(parseIndicesAsBooleans(token, initial.size()));
            } else if (token.startsWith("{")) {
                joltage = parseNumberList(token);
            }
        }
        List<Boolean> target = new ArrayList<>(Collections.nCopies(initial.size(), false));
        return new Machine(initial, target, actions, joltage);
    }

    private MachineSecret parseMachineSecret(String line) {
        List<Boolean> initial = new ArrayList<>();
        List<List<Integer>> actions = new ArrayList<>();
        List<Integer> joltage = new ArrayList<>();

        for (String token : line.split(" ")) {
            if (token.startsWith("[")) {
                initial = parseStateFromBrackets(token);
            } else if (token.startsWith("(")) {
                actions.add(parseIndicesAsIntegers(token, initial.size()));
            } else if (token.startsWith("{")) {
                joltage = parseNumberList(token);
            }
        }
        List<Integer> target = new ArrayList<>(Collections.nCopies(joltage.size(), 0));
        return new MachineSecret(initial, target, actions, joltage);
    }

    // --- Parsing Helpers ---
    private List<Boolean> parseStateFromBrackets(String token) {
        String content = token.substring(1, token.length() - 1);
        List<Boolean> state = new ArrayList<>();
        for (char c : content.toCharArray()) {
            state.add(c == '#');
        }
        return state;
    }

    private List<Boolean> parseIndicesAsBooleans(String token, int size) {
        Set<Integer> indices = parseIndicesSet(token);
        return IntStream.range(0, size)
                .mapToObj(indices::contains)
                .collect(Collectors.toList());
    }

    private List<Integer> parseIndicesAsIntegers(String token, int size) {
        Set<Integer> indices = parseIndicesSet(token);
        return IntStream.range(0, size)
                .mapToObj(i -> indices.contains(i) ? 1 : 0)
                .collect(Collectors.toList());
    }

    private Set<Integer> parseIndicesSet(String token) {
        String content = token.substring(1, token.length() - 1);
        if (content.isEmpty()) return Collections.emptySet();
        return Arrays.stream(content.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toSet());
    }

    private List<Integer> parseNumberList(String token) {
        String content = token.substring(1, token.length() - 1);
        if (content.isEmpty()) return new ArrayList<>();
        return Arrays.stream(content.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    // ==================== PART 1: BFS Solver ====================

    private int findMinActionsBFS(Machine m) {
        if (m.initialState().equals(m.targetState())) return 0;
        Map<List<Boolean>, Integer> distance = new HashMap<>();
        Queue<List<Boolean>> queue = new LinkedList<>();

        queue.add(m.initialState());
        distance.put(m.initialState(), 0);

        while (!queue.isEmpty()) {
            List<Boolean> current = queue.poll();
            int cost = distance.get(current);

            for (var action : m.actions()) {
                List<Boolean> next = new ArrayList<>();
                for (int i = 0; i < current.size(); i++) {
                    next.add(current.get(i) ^ action.get(i));
                }

                if (next.equals(m.targetState())) return cost + 1;
                
                if (!distance.containsKey(next)) {
                    distance.put(next, cost + 1);
                    queue.add(next);
                }
            }
        }
        return Integer.MAX_VALUE;
    }

    // ==================== PART 2: ILP Solver (Google OR-Tools) ====================

    long solveSecret() {
        long totalMoves = 0;
        for (var m : machinesSecret) {
            long res = solveMachineILP(m);
            if (res != Long.MAX_VALUE) {
                totalMoves += res;
                System.out.println("Solved: " + res);
            } else {
                System.out.println("Impossible");
            }
        }
        return totalMoves;
    }

    private long solveMachineILP(MachineSecret m) {
        // 1. Create Solver (SCIP is standard for Mixed Integer Programming)
        MPSolver solver = MPSolver.createSolver("SCIP");
        if (solver == null) {
            System.err.println("Could not create solver SCIP");
            return Long.MAX_VALUE;
        }

        int numActions = m.actions().size();
        int vectorSize = m.joltage().size();

        // 2. Define Variables
        // x[j] = number of times we use vector j. Must be non-negative Integer.
        MPVariable[] x = new MPVariable[numActions];
        for (int j = 0; j < numActions; j++) {
            x[j] = solver.makeIntVar(0.0, Double.POSITIVE_INFINITY, "x_" + j);
        }

        // 3. Define Constraints
        // For each index i in the target vector: sum(action[j][i] * x[j]) == target[i]
        for (int i = 0; i < vectorSize; i++) {
            double targetVal = m.joltage().get(i);
            
            // Constraint: Sum must be exactly targetVal
            MPConstraint constraint = solver.makeConstraint(targetVal, targetVal, "c_" + i);
            
            for (int j = 0; j < numActions; j++) {
                int coef = m.actions().get(j).get(i);
                // Only add if coefficient is non-zero to keep problem sparse/clean
                if (coef != 0) {
                    constraint.setCoefficient(x[j], coef);
                }
            }
        }

        // 4. Define Objective: Minimize Sum(x)
        MPObjective objective = solver.objective();
        for (MPVariable var : x) {
            objective.setCoefficient(var, 1);
        }
        objective.setMinimization();

        // 5. Solve
        final MPSolver.ResultStatus resultStatus = solver.solve();

        // 6. Return Result
        if (resultStatus == MPSolver.ResultStatus.OPTIMAL) {
            return (long) Math.round(objective.value());
        } else {
            return Long.MAX_VALUE;
        }
    }
}