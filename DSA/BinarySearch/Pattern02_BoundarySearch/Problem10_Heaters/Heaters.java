import java.util.Arrays;

/**
 * ============================================================================
 * Problem 10: Heaters (LeetCode 475)
 * ============================================================================
 *
 * Find the minimum radius R such that every house is within radius R
 * of at least one heater.
 *
 * Implementations included:
 * 1. findRadiusUser: User's Dual Binary Search (leftHeater + rightHeater)
 * 2. findRadiusSingleBS: Single lowerBound call per house (2x speedup)
 * 3. findRadiusTwoPointers: Two Pointers scan after sorting both houses and heaters
 * 4. findRadiusBSOnAnswer: Binary Search on Answer Space (Radius R in [0, 10^9])
 * 5. findRadiusWithTrace: Step-by-step console trace visualization
 * ============================================================================
 */
public class Heaters {

    // -------------------------------------------------------------------------
    // Approach 1: User's Dual Binary Search Solution
    // -------------------------------------------------------------------------
    public static int findRadiusUser(int[] houses, int[] heaters) {
        int[] sortedHeaters = heaters.clone();
        Arrays.sort(sortedHeaters);
        int maxRadius = 0;

        for (int house : houses) {
            int left = leftHeater(house, sortedHeaters);
            int right = rightHeater(house, sortedHeaters);

            int leftRadius = (left == -1) ? Integer.MAX_VALUE : house - left;
            int rightRadius = (right == -1) ? Integer.MAX_VALUE : right - house;

            maxRadius = Math.max(maxRadius, Math.min(leftRadius, rightRadius));
        }
        return maxRadius;
    }

    public static int leftHeater(int house, int[] heaters) {
        int low = 0, high = heaters.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (heaters[mid] > house) high = mid - 1;
            else low = mid + 1;
        }
        return (high == -1) ? -1 : heaters[high];
    }

    public static int rightHeater(int house, int[] heaters) {
        int low = 0, high = heaters.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (heaters[mid] < house) low = mid + 1;
            else high = mid;
        }
        return (high == heaters.length) ? -1 : heaters[high];
    }

    // -------------------------------------------------------------------------
    // Approach 2: Single Binary Search Call per House (Industry Standard)
    // -------------------------------------------------------------------------
    public static int findRadiusSingleBS(int[] houses, int[] heaters) {
        int[] sortedHeaters = heaters.clone();
        Arrays.sort(sortedHeaters);
        int m = sortedHeaters.length;
        int maxRadius = 0;

        for (int house : houses) {
            int low = 0, high = m;
            // lower_bound: first heater >= house
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (sortedHeaters[mid] < house) low = mid + 1;
                else high = mid;
            }

            int distRight = (high < m) ? sortedHeaters[high] - house : Integer.MAX_VALUE;
            int distLeft = (high > 0) ? house - sortedHeaters[high - 1] : Integer.MAX_VALUE;

            maxRadius = Math.max(maxRadius, Math.min(distLeft, distRight));
        }
        return maxRadius;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Two Pointers Scan (O((n+m) log ...) Sort + O(n+m) Scan)
    // -------------------------------------------------------------------------
    public static int findRadiusTwoPointers(int[] houses, int[] heaters) {
        int[] h = houses.clone();
        int[] t = heaters.clone();
        Arrays.sort(h);
        Arrays.sort(t);

        int i = 0; // heater pointer
        int maxRadius = 0;

        for (int house : h) {
            // While next heater is closer to this house than current heater, advance
            while (i < t.length - 1 && Math.abs(t[i + 1] - house) <= Math.abs(t[i] - house)) {
                i++;
            }
            maxRadius = Math.max(maxRadius, Math.abs(t[i] - house));
        }
        return maxRadius;
    }

    // -------------------------------------------------------------------------
    // Approach 4: Binary Search on Answer Space (Radius R in [0, 10^9])
    // -------------------------------------------------------------------------
    public static int findRadiusBSOnAnswer(int[] houses, int[] heaters) {
        int[] h = houses.clone();
        int[] t = heaters.clone();
        Arrays.sort(h);
        Arrays.sort(t);

        int low = 0, high = 1_000_000_000;
        int ans = high;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (canCover(h, t, mid)) {
                ans = mid;
                high = mid - 1; // Try smaller radius
            } else {
                low = mid + 1;  // Radius too small
            }
        }
        return ans;
    }

    private static boolean canCover(int[] houses, int[] heaters, int r) {
        int heaterIdx = 0;
        for (int house : houses) {
            // Advance heater while heater + r < house
            while (heaterIdx < heaters.length && (long) heaters[heaterIdx] + r < house) {
                heaterIdx++;
            }
            if (heaterIdx == heaters.length || (long) heaters[heaterIdx] - r > house) {
                return false;
            }
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Demonstrates Step-by-Step Distance Calculations
    // -------------------------------------------------------------------------
    public static void findRadiusWithTrace(int[] houses, int[] heaters) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE VISUALIZATION FOR LC 475 (HEATERS)");
        System.out.println(" Houses : " + Arrays.toString(houses));
        System.out.println(" Heaters: " + Arrays.toString(heaters));
        System.out.println("=======================================================");

        int[] sortedHeaters = heaters.clone();
        Arrays.sort(sortedHeaters);
        System.out.println(" Sorted Heaters: " + Arrays.toString(sortedHeaters) + "\n");

        int maxRadius = 0;
        int m = sortedHeaters.length;

        for (int i = 0; i < houses.length; i++) {
            int house = houses[i];
            int low = 0, high = m;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (sortedHeaters[mid] < house) low = mid + 1;
                else high = mid;
            }

            Integer leftH = (high > 0) ? sortedHeaters[high - 1] : null;
            Integer rightH = (high < m) ? sortedHeaters[high] : null;

            int distLeft = (leftH != null) ? house - leftH : Integer.MAX_VALUE;
            int distRight = (rightH != null) ? rightH - house : Integer.MAX_VALUE;
            int bestDist = Math.min(distLeft, distRight);
            maxRadius = Math.max(maxRadius, bestDist);

            System.out.printf(" House #%d at pos %3d | Left Heater: %s (dist=%s) | Right Heater: %s (dist=%s) -> Min Dist = %d (MaxRadius so far = %d)%n",
                    i, house,
                    (leftH != null ? String.valueOf(leftH) : "NONE"),
                    (distLeft != Integer.MAX_VALUE ? String.valueOf(distLeft) : "INF"),
                    (rightH != null ? String.valueOf(rightH) : "NONE"),
                    (distRight != Integer.MAX_VALUE ? String.valueOf(distRight) : "INF"),
                    bestDist, maxRadius);
        }

        System.out.println("\n Final Required Global Radius: " + maxRadius);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Case Container
    // -------------------------------------------------------------------------
    static class TestCase {
        String description;
        int[] houses;
        int[] heaters;
        int expected;

        TestCase(String description, int[] houses, int[] heaters, int expected) {
            this.description = description;
            this.houses = houses;
            this.heaters = heaters;
            this.expected = expected;
        }
    }

    // -------------------------------------------------------------------------
    // Main Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        TestCase[] testCases = new TestCase[]{
                new TestCase(
                        "LeetCode Example 1: Single heater in middle",
                        new int[]{1, 2, 3},
                        new int[]{2},
                        1
                ),
                new TestCase(
                        "LeetCode Example 2: Two heaters on ends",
                        new int[]{1, 2, 3, 4},
                        new int[]{1, 4},
                        1
                ),
                new TestCase(
                        "LeetCode Example 3: Two houses, single heater",
                        new int[]{1, 5},
                        new int[]{2},
                        3
                ),
                new TestCase(
                        "Single house, single heater at same pos",
                        new int[]{5},
                        new int[]{5},
                        0
                ),
                new TestCase(
                        "Single house, single heater at different pos",
                        new int[]{10},
                        new int[]{3},
                        7
                ),
                new TestCase(
                        "All houses to left of all heaters",
                        new int[]{1, 2, 3},
                        new int[]{10, 20},
                        9 // house 1 to heater 10
                ),
                new TestCase(
                        "All houses to right of all heaters",
                        new int[]{20, 25},
                        new int[]{5, 10},
                        15 // house 25 to heater 10
                ),
                new TestCase(
                        "Multiple duplicate heaters at same pos",
                        new int[]{1, 2, 3},
                        new int[]{2, 2, 2},
                        1
                ),
                new TestCase(
                        "Unsorted houses and unsorted heaters",
                        new int[]{5, 1, 3},
                        new int[]{4, 1},
                        1
                ),
                new TestCase(
                        "Large coordinates (10^9 range)",
                        new int[]{1, 1000000000},
                        new int[]{500000000},
                        500000000
                ),
                new TestCase(
                        "Two heaters equidistant to a house",
                        new int[]{3},
                        new int[]{1, 5},
                        2
                ),
                new TestCase(
                        "Houses exactly matching heaters",
                        new int[]{1, 4, 7},
                        new int[]{1, 4, 7},
                        0
                )
        };

        System.out.println("=========================================================================================================");
        System.out.printf("%-5s | %-42s | %-8s | %-8s | %-8s | %-8s | %-6s%n",
                "Test#", "Description", "Expected", "User", "SingleBS", "TwoPoint", "Status");
        System.out.println("=========================================================================================================");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int resUser = findRadiusUser(tc.houses, tc.heaters);
            int resSingle = findRadiusSingleBS(tc.houses, tc.heaters);
            int resTP = findRadiusTwoPointers(tc.houses, tc.heaters);
            int resAns = findRadiusBSOnAnswer(tc.houses, tc.heaters);

            boolean match = (resUser == tc.expected)
                    && (resSingle == tc.expected)
                    && (resTP == tc.expected)
                    && (resAns == tc.expected);

            String status = match ? "[PASS]" : "[FAIL]";
            if (match) passed++;

            System.out.printf("#%-4d | %-42s | %-8d | %-8d | %-8d | %-8d | %s%n",
                    testIndex++,
                    tc.description.length() > 42 ? tc.description.substring(0, 39) + "..." : tc.description,
                    tc.expected,
                    resUser,
                    resSingle,
                    resTP,
                    status);

            if (!match) {
                System.err.printf("   MISMATCH in '%s': expected=%d, user=%d, single=%d, tp=%d, ansBS=%d%n",
                        tc.description, tc.expected, resUser, resSingle, resTP, resAns);
            }
        }

        System.out.println("=========================================================================================================");
        System.out.printf(" SUMMARY: %d / %d Tests Passed%n", passed, testCases.length);
        System.out.println("=========================================================================================================");

        // Run interactive visual trace on Example 3
        findRadiusWithTrace(new int[]{1, 5}, new int[]{2});
    }
}
