import java.util.Arrays;

/**
 * Problem 11: Find Smallest Letter Greater Than Target (LeetCode 744)
 * Pattern: Monotonic Predicate - FIRST TRUE (Upper Bound with Circular Wrap)
 *
 * Approaches Implemented:
 * 1. nextGreatestLetterFirstTrue  : User's First True Binary Search with range [0, n] (O(log n))
 * 2. nextGreatestLetterUpperBound : Classic Upper Bound with range [0, n - 1] (O(log n))
 * 3. nextGreatestLetterLinear     : Linear Scan (O(n))
 * 4. nextGreatestLetterAlphabetSeen : 26-element alphabet boolean array (O(n + 26))
 */
public class FindSmallestLetterGreaterThanTarget {

    /**
     * Approach 1: First True Binary Search (User's Solution)
     *
     * Invariant: Search in [0, n].
     * Predicate: letters[mid] > target (F F F T T)
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     */
    public static char nextGreatestLetterFirstTrue(char[] letters, char target) {
        int low = 0;
        int high = letters.length;

        // FIRST TRUE: find first index where letters[mid] > target
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (letters[mid] - target <= 0) {
                low = mid + 1; // eliminate left & mid
            } else {
                high = mid;    // mid could be the answer
            }
        }

        // Circular wrap-around
        if (low == letters.length) {
            low = 0;
        }

        return letters[low];
    }

    /**
     * Approach 2: Classic Closed-Interval Upper Bound (low <= high)
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     */
    public static char nextGreatestLetterUpperBound(char[] letters, char target) {
        int low = 0;
        int high = letters.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (letters[mid] <= target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        // Modulo cleanly wraps letters.length back to 0
        return letters[low % letters.length];
    }

    /**
     * Approach 3: Linear Scan
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(1)
     */
    public static char nextGreatestLetterLinear(char[] letters, char target) {
        for (char c : letters) {
            if (c > target) {
                return c;
            }
        }
        return letters[0];
    }

    /**
     * Approach 4: Alphabet Seen Array
     *
     * Since letters only contain lowercase English characters ('a' through 'z'):
     *
     * Time Complexity:  O(n + 26) = O(n)
     * Space Complexity: O(26) = O(1)
     */
    public static char nextGreatestLetterAlphabetSeen(char[] letters, char target) {
        boolean[] seen = new boolean[26];
        for (char c : letters) {
            seen[c - 'a'] = true;
        }

        char curr = target;
        while (true) {
            curr++;
            if (curr > 'z') {
                curr = 'a'; // circular wrap around
            }
            if (seen[curr - 'a']) {
                return curr;
            }
        }
    }

    /**
     * Default method delegating to user's implementation.
     */
    public static char nextGreatestLetter(char[] letters, char target) {
        return nextGreatestLetterFirstTrue(letters, target);
    }

    /**
     * Visual execution trace for step-by-step binary search walkthrough.
     */
    public static char nextGreatestLetterWithTrace(char[] letters, char target) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for letters = " + Arrays.toString(letters) + ", target = '" + target + "'");
        System.out.println("Pattern: FIRST TRUE for predicate: letters[mid] > '" + target + "'");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = letters.length;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            boolean isTrue = letters[mid] > target;

            System.out.printf("Step %02d: low = %d, high = %d | mid = %d (letters[mid] = '%c')%n",
                    step++, low, high, mid, letters[mid]);
            System.out.printf("  Predicate (letters[%d] > '%c')? -> %b%n", mid, target, isTrue);

            if (!isTrue) {
                System.out.printf("  -> '%c' <= '%c' [FALSE] -> eliminate mid and left -> low = %d%n",
                        letters[mid], target, mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("  -> '%c' > '%c' [TRUE] -> keep candidate mid -> high = %d%n",
                        letters[mid], target, mid);
                high = mid;
            }
        }

        char result = letters[low % letters.length];
        System.out.printf("Converged at low = %d. Final character (with wrap low %% %d): '%c'%n",
                low, letters.length, result);
        System.out.println("--------------------------------------------------\n");
        return result;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        char[] letters;
        char target;
        char expected;

        TestCase(String description, char[] letters, char target, char expected) {
            this.description = description;
            this.letters = letters;
            this.target = target;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   PROBLEM 11: FIND SMALLEST LETTER GREATER THAN TARGET (TEST)    ");
        System.out.println("==================================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1 (target < all)", new char[]{'c', 'f', 'j'}, 'a', 'c'),
            new TestCase("LeetCode Example 2 (target == first)", new char[]{'c', 'f', 'j'}, 'c', 'f'),
            new TestCase("LeetCode Example 3 (target > all -> wrap)", new char[]{'x', 'x', 'y', 'y'}, 'z', 'x'),

            // Middle In-Between Targets
            new TestCase("Target between 'c' and 'f'", new char[]{'c', 'f', 'j'}, 'd', 'f'),
            new TestCase("Target between 'f' and 'j'", new char[]{'c', 'f', 'j'}, 'g', 'j'),
            new TestCase("Target equals last element -> wrap", new char[]{'c', 'f', 'j'}, 'j', 'c'),

            // Heavy Duplicates
            new TestCase("Duplicates of target at start", new char[]{'e', 'e', 'e', 'e', 'e', 'n', 'n'}, 'e', 'n'),
            new TestCase("Duplicates at end", new char[]{'a', 'a', 'a', 'b'}, 'a', 'b'),
            new TestCase("Duplicates wrap around", new char[]{'a', 'a', 'b', 'b'}, 'b', 'a'),

            // Two Element Arrays
            new TestCase("Two element array, target matches first", new char[]{'a', 'b'}, 'a', 'b'),
            new TestCase("Two element array, target matches second -> wrap", new char[]{'a', 'b'}, 'b', 'a'),
            new TestCase("Two element array, target < both", new char[]{'m', 'z'}, 'c', 'm'),

            // Alphabet Spanning
            new TestCase("Long array with jump", new char[]{'a', 'c', 'f', 'h', 'm', 'p', 't', 'w'}, 'k', 'm')
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            char resFirstTrue  = nextGreatestLetterFirstTrue(t.letters, t.target);
            char resUpperBound = nextGreatestLetterUpperBound(t.letters, t.target);
            char resLinear     = nextGreatestLetterLinear(t.letters, t.target);
            char resAlphabet   = nextGreatestLetterAlphabetSeen(t.letters, t.target);

            boolean allMatch = (resFirstTrue == t.expected) && (resUpperBound == t.expected)
                    && (resLinear == t.expected) && (resAlphabet == t.expected);

            if (allMatch) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  letters : %s, target: '%c'%n", Arrays.toString(t.letters), t.target);
            System.out.printf("  Expected: '%c' | FirstTrue = '%c' | UpperBound = '%c' | Linear = '%c' | Alphabet = '%c'%n",
                    t.expected, resFirstTrue, resUpperBound, resLinear, resAlphabet);
            System.out.printf("  Status  : %s%n%n", allMatch ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across ALL 4 approaches!%n", passed, tests.length);
        System.out.println("==================================================================\n");

        // Step-by-step trace visualization
        nextGreatestLetterWithTrace(new char[]{'c', 'f', 'j'}, 'c');
        nextGreatestLetterWithTrace(new char[]{'c', 'f', 'j'}, 'j');
    }
}
