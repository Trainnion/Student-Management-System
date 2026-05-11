import java.util.Arrays;
import java.util.Scanner;

/**
 * Student Grades Management System — VERSION 2
 * Fully interactive: the user enters the number of students,
 * their names, and their scores at runtime.
 *
 * Features:
 *  - Dynamic array sizing based on user input
 *  - Input validation (score range, letters-only name)
 *  - Calculate class average (for-each loop)
 *  - Find highest and lowest scores
 *  - Display sorted ranking (bubble sort)
 *  - Grade distribution (for-each loop)
 *  - Search student by name (linear search)
 *  - Post-analysis menu: search, calculate another class, or quit
 */
public class StudentGradesV2 {

    static final String DIVIDER  = "=".repeat(55);
    static final String THIN_DIV = "-".repeat(55);

    // ───────────────────────────────────────────────────────────
    //  ENTRY POINT
    //  Uses an outer while loop so the user can calculate
    //  as many classes as they want without restarting the program.
    // ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        printBanner();

        // Outer loop — repeats the whole class calculation when the
        // user picks "Calculate another class" from the post-menu.
        boolean runAgain = true;
        while (runAgain) {

            // ── 1. Get number of students ───────────────────────
            System.out.print("How many students will you enter? (2-50): ");
            int n = readInt(scanner, 2, 50);

            // ── 2. Declare arrays dynamically ───────────────────
            String[] names  = new String[n];
            int[]    scores = new int[n];

            // ── 3. Input names and scores in a loop ─────────────
            System.out.println();
            for (int i = 0; i < n; i++) {
                System.out.print("  Student " + (i + 1) + " name        : ");
                names[i] = readName(scanner);

                System.out.print("  Student " + (i + 1) + " score (0-100): ");
                scores[i] = readInt(scanner, 0, 100);
                System.out.println();
            }

            // ── 4. Display original roster ───────────────────────
            displayRoster(names, scores);

            // ── 5. Class statistics ──────────────────────────────
            double average = calculateAverage(scores);
            int    highIdx = findHighestIndex(scores);
            int    lowIdx  = findLowestIndex(scores);

            System.out.println("\n" + DIVIDER);
            System.out.println("  CLASS STATISTICS");
            System.out.println(DIVIDER);
            System.out.printf("  Class average  : %.2f%n", average);
            System.out.printf("  Highest score  : %d  (%s)%n", scores[highIdx], names[highIdx]);
            System.out.printf("  Lowest  score  : %d  (%s)%n", scores[lowIdx],  names[lowIdx]);

            // ── 6. Sorted ranking ────────────────────────────────
            displaySortedRoster(names, scores);

            // ── 7. Grade distribution ────────────────────────────
            displayGradeDistribution(scores);

            // ── 8. Post-analysis menu (search / new class / quit) ──
            runAgain = postMenu(names, scores, scanner);
        }

        System.out.println("\n  Goodbye!");
        scanner.close();
    }

    // ───────────────────────────────────────────────────────────
    //  DISPLAY — ORIGINAL ROSTER
    // ───────────────────────────────────────────────────────────
    static void displayRoster(String[] names, int[] scores) {
        System.out.println("\n" + DIVIDER);
        System.out.printf("  %-5s %-20s %-8s %-6s%n", "No.", "Name", "Score", "Grade");
        System.out.println(THIN_DIV);

        for (int i = 0; i < names.length; i++) {             // for loop (needs index)
            System.out.printf("  %-5d %-20s %-8d %-6s%n",
                    (i + 1), names[i], scores[i], letterGrade(scores[i]));
        }
        System.out.println(DIVIDER);
    }

    // ───────────────────────────────────────────────────────────
    //  DISPLAY — SORTED ROSTER (Descending)
    // ───────────────────────────────────────────────────────────
    static void displaySortedRoster(String[] names, int[] scores) {
        int n = names.length;

        // Copy arrays to avoid modifying the originals
        String[] sortedNames  = Arrays.copyOf(names,  n);
        int[]    sortedScores = Arrays.copyOf(scores, n);

        // Bubble sort — descending order
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (sortedScores[j] < sortedScores[j + 1]) {
                    // Swap scores
                    int    tmpScore        = sortedScores[j];
                    sortedScores[j]        = sortedScores[j + 1];
                    sortedScores[j + 1]    = tmpScore;
                    // Swap names (keep parallel arrays in sync)
                    String tmpName         = sortedNames[j];
                    sortedNames[j]         = sortedNames[j + 1];
                    sortedNames[j + 1]     = tmpName;
                }
            }
        }

        System.out.println("\n" + DIVIDER);
        System.out.println("  SORTED RANKING  (Highest to Lowest)");
        System.out.println(THIN_DIV);
        System.out.printf("  %-5s %-20s %-8s %-6s%n", "Rank", "Name", "Score", "Grade");
        System.out.println(THIN_DIV);

        int rank = 1;
        for (int i = 0; i < sortedNames.length; i++) {
            System.out.printf("  %-5d %-20s %-8d %-6s%n",
                    rank++, sortedNames[i], sortedScores[i], letterGrade(sortedScores[i]));
        }
        System.out.println(DIVIDER);
    }

    // ───────────────────────────────────────────────────────────
    //  GRADE DISTRIBUTION
    // ───────────────────────────────────────────────────────────
    static void displayGradeDistribution(int[] scores) {
        int[] counts = new int[5]; // index: 0=A, 1=B, 2=C, 3=D, 4=F

        for (int score : scores) {           // for-each loop
            if      (score >= 90) counts[0]++;
            else if (score >= 80) counts[1]++;
            else if (score >= 70) counts[2]++;
            else if (score >= 60) counts[3]++;
            else                  counts[4]++;
        }

        String[] labels = {"A (90-100)", "B (80-89)", "C (70-79)", "D (60-69)", "F (below 60)"};

        System.out.println("\n" + DIVIDER);
        System.out.println("  GRADE DISTRIBUTION");
        System.out.println(THIN_DIV);

        for (int i = 0; i < labels.length; i++) {
            String bar = "*".repeat(counts[i] * 3);
            System.out.printf("  %-14s : %-20s %d%n", labels[i], bar, counts[i]);
        }
        System.out.println(DIVIDER);
    }

    // ───────────────────────────────────────────────────────────
    //  POST-ANALYSIS MENU
    //  Shown after every class analysis. Returns true if the
    //  user wants to calculate another class, false to exit.
    // ───────────────────────────────────────────────────────────
    static boolean postMenu(String[] names, int[] scores, Scanner scanner) {
        System.out.println("\n" + DIVIDER);
        System.out.println("  WHAT WOULD YOU LIKE TO DO NEXT?");
        System.out.println(THIN_DIV);

        while (true) {
            System.out.println("  1. Enter student name to search");
            System.out.println("  2. Calculate another class");
            System.out.print("  (or type 'quit' to exit): ");

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) {
                return false;   // signal outer loop to stop

            } else if (input.equals("1")) {
                // Search for a student, then show the menu again
                System.out.print("\n  Enter student name: ");
                String query = scanner.nextLine().trim();
                int idx = linearSearch(names, query);
                if (idx != -1) {
                    System.out.printf("  FOUND  >> %-20s | Score: %-4d | Grade: %s%n%n",
                            names[idx], scores[idx], letterGrade(scores[idx]));
                } else {
                    System.out.println("  NOT FOUND >> \"" + query
                            + "\" -- check spelling and try again.\n");
                }
                // Loop back to show menu again

            } else if (input.equals("2")) {
                return true;    // signal outer loop to restart

            } else {
                System.out.println("  Invalid choice. Please enter 1, 2, or 'quit'.\n");
            }
        }
    }

    // ───────────────────────────────────────────────────────────
    //  ALGORITHMS
    // ───────────────────────────────────────────────────────────

    /** Calculates and returns the class average score. */
    static double calculateAverage(int[] scores) {
        int sum = 0;
        for (int score : scores) {   // for-each loop
            sum += score;
        }
        return (double) sum / scores.length;
    }

    /** Returns the array index of the highest score. */
    static int findHighestIndex(int[] scores) {
        int maxIdx = 0;
        for (int i = 1; i < scores.length; i++) {
            if (scores[i] > scores[maxIdx]) maxIdx = i;
        }
        return maxIdx;
    }

    /** Returns the array index of the lowest score. */
    static int findLowestIndex(int[] scores) {
        int minIdx = 0;
        for (int i = 1; i < scores.length; i++) {
            if (scores[i] < scores[minIdx]) minIdx = i;
        }
        return minIdx;
    }

    /**
     * Linear search — case-insensitive name match.
     * Returns the index if found, or -1 if not found.
     */
    static int linearSearch(String[] names, String query) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equalsIgnoreCase(query)) return i;
        }
        return -1;
    }

    /** Maps a numeric score to a letter grade. */
    static String letterGrade(int score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    // ───────────────────────────────────────────────────────────
    //  INPUT VALIDATION HELPERS
    // ───────────────────────────────────────────────────────────

    /**
     * Reads an integer in [min, max] from stdin.
     * Re-prompts until a valid value is entered.
     */
    static int readInt(Scanner scanner, int min, int max) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
                System.out.printf("  Please enter a number between %d and %d: ", min, max);
            } catch (NumberFormatException e) {
                System.out.print("  Invalid input. Enter a whole number: ");
            }
        }
    }

    /**
     * Reads a non-blank, letters-and-spaces-only name from stdin.
     * Re-prompts until a valid name is entered.
     */
    static String readName(Scanner scanner) {
        while (true) {
            String name = scanner.nextLine().trim();
            if (!name.isEmpty() && name.matches("[a-zA-Z ]+")) {
                return name;
            }
            System.out.print("  Name must contain letters only. Try again: ");
        }
    }

    // ───────────────────────────────────────────────────────────
    //  BANNER
    // ───────────────────────────────────────────────────────────
    static void printBanner() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("   STUDENT GRADES MANAGEMENT SYSTEM — V2");
        System.out.println("   Interactive Input | Arrays | Loops | Search");
        System.out.println(DIVIDER);
        System.out.println();
    }
}