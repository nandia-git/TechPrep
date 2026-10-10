import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================================
 * Problem 01: Ninja's Training (Coding Ninjas / AtCoder Vacation / LeetCode 256)
 * Pattern 02: 2D Dynamic Programming / Multi-Choice State Transitions
 * ============================================================================
 *
 * Problem Statement:
 * A Ninja is planning an N days-long training schedule. Each day, the Ninja can
 * perform any one of 3 activities:
 *   - Activity 0: Running
 *   - Activity 1: Fighting Practice
 *   - Activity 2: Learning New Moves
 *
 * Each activity on day i yields merit points given in an N x 3 array points[N][3].
 *
 * Rule / Constraint:
 * The Ninja CANNOT perform the same activity on two consecutive days.
 *
 * Return the maximum merit points the Ninja can earn after N days.
 *
 * Implementations included:
 * 1. ninjaTrainingUserSpaceOptimized: User's Sol 4 - Rolling 3 variables O(N) Time, O(1) Space
 * 2. ninjaTrainingCanonicalSpaceOptimized: Canonical O(N) Time, O(1) Space (generalized for K choices)
 * 3. ninjaTrainingUserTabulation: User's Sol 3 - Bottom-Up Tabulation O(N) Time, O(N) Space
 * 4. ninjaTrainingUserMemoization: User's Sol 2 - Top-Down Memoization O(N) Time, O(N) Space
 * 5. ninjaTrainingUserRecursion: User's Sol 1 - Pure Recursion (tested on N <= 15)
 * 6. ninjaTrainingWithReconstruction: Returns max points and full day-by-day activity schedule
 * 7. ninjaTrainingWithTrace: Formatted visual trace matrix showing state transitions
 * ============================================================================
 */
public class NinjasTraining {

    // -------------------------------------------------------------------------
    // Approach 1: User's Space-Optimized Solution (O(N) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // Maintains 3 rolling variables tracking the optimal points ending in each activity.
    public static int ninjaTrainingUserSpaceOptimized(int n, int[][] points) {
        if (points == null || n <= 0) return 0;

        int prevDayActivity1 = points[0][0];
        int prevDayActivity2 = points[0][1];
        int prevDayActivity3 = points[0][2];

        for (int i = 1; i < points.length; i++) {
            int currDayActivity1 = points[i][0] + Math.max(prevDayActivity2, prevDayActivity3);
            int currDayActivity2 = points[i][1] + Math.max(prevDayActivity1, prevDayActivity3);
            int currDayActivity3 = points[i][2] + Math.max(prevDayActivity1, prevDayActivity2);

            prevDayActivity1 = currDayActivity1;
            prevDayActivity2 = currDayActivity2;
            prevDayActivity3 = currDayActivity3;
        }

        return Math.max(prevDayActivity1, Math.max(prevDayActivity2, prevDayActivity3));
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Generalized Space-Optimized (O(N) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // Works with arbitrary K activities (here K = 3) using an array of size K.
    public static int ninjaTrainingCanonicalSpaceOptimized(int n, int[][] points) {
        if (points == null || n <= 0) return 0;
        int k = points[0].length; // number of activities (3)

        int[] prev = new int[k];
        for (int act = 0; act < k; act++) {
            prev[act] = points[0][act];
        }

        for (int day = 1; day < n; day++) {
            int[] curr = new int[k];
            for (int act = 0; act < k; act++) {
                int maxOther = 0;
                for (int prevAct = 0; prevAct < k; prevAct++) {
                    if (prevAct != act) {
                        maxOther = Math.max(maxOther, prev[prevAct]);
                    }
                }
                curr[act] = points[day][act] + maxOther;
            }
            prev = curr;
        }

        int maxPoints = 0;
        for (int val : prev) {
            maxPoints = Math.max(maxPoints, val);
        }
        return maxPoints;
    }

    // -------------------------------------------------------------------------
    // Approach 3: User's Sol 3 - Bottom-Up Tabulation (O(N) Time, O(N) Space)
    // -------------------------------------------------------------------------
    // dp[i][act] = maximum points earned up to day i given that day i ends with act.
    public static int ninjaTrainingUserTabulation(int n, int[][] points) {
        if (points == null || n <= 0) return 0;

        int[][] dp = new int[n][3];
        dp[0][0] = points[0][0];
        dp[0][1] = points[0][1];
        dp[0][2] = points[0][2];

        for (int i = 1; i < points.length; i++) {
            dp[i][0] = points[i][0] + Math.max(dp[i - 1][1], dp[i - 1][2]);
            dp[i][1] = points[i][1] + Math.max(dp[i - 1][0], dp[i - 1][2]);
            dp[i][2] = points[i][2] + Math.max(dp[i - 1][0], dp[i - 1][1]);
        }

        return Math.max(dp[n - 1][0], Math.max(dp[n - 1][1], dp[n - 1][2]));
    }

    // -------------------------------------------------------------------------
    // Approach 4: User's Sol 2 - Top-Down Memoization (O(N) Time, O(N) Space)
    // -------------------------------------------------------------------------
    public static int ninjaTrainingUserMemoization(int n, int[][] points) {
        if (points == null || n <= 0) return 0;

        int[][] dp = new int[n][4]; // index 3 represents initial state (no previous activity)
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }

        return memoHelper(n - 1, 3, points, dp);
    }

    private static int memoHelper(int day, int lastActivity, int[][] points, int[][] dp) {
        if (day == 0) {
            int maxPt = 0;
            for (int act = 0; act < 3; act++) {
                if (act != lastActivity) {
                    maxPt = Math.max(maxPt, points[0][act]);
                }
            }
            return maxPt;
        }

        if (dp[day][lastActivity] != -1) {
            return dp[day][lastActivity];
        }

        int maxPt = 0;
        for (int act = 0; act < 3; act++) {
            if (act != lastActivity) {
                int total = points[day][act] + memoHelper(day - 1, act, points, dp);
                maxPt = Math.max(maxPt, total);
            }
        }

        return dp[day][lastActivity] = maxPt;
    }

    // -------------------------------------------------------------------------
    // Approach 5: User's Sol 1 - Pure Recursion (O(3^N) Time, O(N) Stack)
    // -------------------------------------------------------------------------
    public static int ninjaTrainingUserRecursion(int n, int[][] points) {
        if (points == null || n <= 0) return 0;
        return recurseHelper(n - 1, 3, points);
    }

    private static int recurseHelper(int day, int lastActivity, int[][] points) {
        if (day == 0) {
            int maxPt = 0;
            for (int act = 0; act < 3; act++) {
                if (act != lastActivity) {
                    maxPt = Math.max(maxPt, points[0][act]);
                }
            }
            return maxPt;
        }

        int maxPt = 0;
        for (int act = 0; act < 3; act++) {
            if (act != lastActivity) {
                int total = points[day][act] + recurseHelper(day - 1, act, points);
                maxPt = Math.max(maxPt, total);
            }
        }

        return maxPt;
    }

    // -------------------------------------------------------------------------
    // Approach 6: Day-by-Day Schedule Reconstruction
    // -------------------------------------------------------------------------
    public static class ScheduledDay {
        public int day;
        public int activityIndex;
        public String activityName;
        public int pointsEarned;

        public ScheduledDay(int day, int activityIndex, String activityName, int pointsEarned) {
            this.day = day;
            this.activityIndex = activityIndex;
            this.activityName = activityName;
            this.pointsEarned = pointsEarned;
        }

        @Override
        public String toString() {
            return String.format("Day %d: %s (act %d, +%d pts)", day, activityName, activityIndex, pointsEarned);
        }
    }

    public static class TrainingPlanResult {
        public int maxPoints;
        public List<ScheduledDay> schedule;

        public TrainingPlanResult(int maxPoints, List<ScheduledDay> schedule) {
            this.maxPoints = maxPoints;
            this.schedule = schedule;
        }
    }

    private static final String[] ACTIVITY_NAMES = {"Running", "Fighting Practice", "Learning Moves"};

    public static TrainingPlanResult ninjaTrainingWithReconstruction(int n, int[][] points) {
        if (points == null || n <= 0) {
            return new TrainingPlanResult(0, Collections.emptyList());
        }

        int[][] dp = new int[n][3];
        dp[0][0] = points[0][0];
        dp[0][1] = points[0][1];
        dp[0][2] = points[0][2];

        for (int i = 1; i < n; i++) {
            dp[i][0] = points[i][0] + Math.max(dp[i - 1][1], dp[i - 1][2]);
            dp[i][1] = points[i][1] + Math.max(dp[i - 1][0], dp[i - 1][2]);
            dp[i][2] = points[i][2] + Math.max(dp[i - 1][0], dp[i - 1][1]);
        }

        // Find best final day activity
        int bestLastAct = 0;
        if (dp[n - 1][1] > dp[n - 1][bestLastAct]) bestLastAct = 1;
        if (dp[n - 1][2] > dp[n - 1][bestLastAct]) bestLastAct = 2;
        int maxPoints = dp[n - 1][bestLastAct];

        // Backtrack path
        List<ScheduledDay> schedule = new ArrayList<>();
        int currAct = bestLastAct;

        for (int day = n - 1; day >= 0; day--) {
            schedule.add(new ScheduledDay(day, currAct, ACTIVITY_NAMES[currAct], points[day][currAct]));

            if (day > 0) {
                // Determine which activity on day - 1 led to dp[day][currAct]
                int neededPrev = dp[day][currAct] - points[day][currAct];
                int prevActChosen = -1;
                for (int prevAct = 0; prevAct < 3; prevAct++) {
                    if (prevAct != currAct && dp[day - 1][prevAct] == neededPrev) {
                        prevActChosen = prevAct;
                        break;
                    }
                }
                currAct = prevActChosen;
            }
        }

        Collections.reverse(schedule);
        return new TrainingPlanResult(maxPoints, schedule);
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper for Interview Demonstrations
    // -------------------------------------------------------------------------
    public static void ninjaTrainingWithTrace(int[][] points) {
        int n = points.length;
        System.out.println("============================================================================");
        System.out.printf("VISUAL NINJA'S TRAINING TRACE (N = %d days)%n", n);
        System.out.println("============================================================================");

        int[][] dp = new int[n][3];
        dp[0][0] = points[0][0];
        dp[0][1] = points[0][1];
        dp[0][2] = points[0][2];

        System.out.printf("[Day 0 Base Cases] Act 0 (Running): %3d | Act 1 (Fighting): %3d | Act 2 (Learning): %3d%n",
                dp[0][0], dp[0][1], dp[0][2]);

        for (int day = 1; day < n; day++) {
            dp[day][0] = points[day][0] + Math.max(dp[day - 1][1], dp[day - 1][2]);
            dp[day][1] = points[day][1] + Math.max(dp[day - 1][0], dp[day - 1][2]);
            dp[day][2] = points[day][2] + Math.max(dp[day - 1][0], dp[day - 1][1]);

            System.out.printf("[Day %d Transitions]%n", day);
            System.out.printf("   Act 0: pts[%d][0]=%2d + max(dp[%d][1]=%3d, dp[%d][2]=%3d) = %3d%n",
                    day, points[day][0], day - 1, dp[day - 1][1], day - 1, dp[day - 1][2], dp[day][0]);
            System.out.printf("   Act 1: pts[%d][1]=%2d + max(dp[%d][0]=%3d, dp[%d][2]=%3d) = %3d%n",
                    day, points[day][1], day - 1, dp[day - 1][0], day - 1, dp[day - 1][2], dp[day][1]);
            System.out.printf("   Act 2: pts[%d][2]=%2d + max(dp[%d][0]=%3d, dp[%d][1]=%3d) = %3d%n",
                    day, points[day][2], day - 1, dp[day - 1][0], day - 1, dp[day - 1][1], dp[day][2]);
        }

        TrainingPlanResult res = ninjaTrainingWithReconstruction(n, points);
        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("FINAL MAX MERIT POINTS: %d%n", res.maxPoints);
        System.out.println("OPTIMAL SCHEDULE:");
        for (ScheduledDay sd : res.schedule) {
            System.out.println("  " + sd);
        }
        System.out.println("============================================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Harness & Verification Suite
    // -------------------------------------------------------------------------
    static class TestCase {
        String name;
        int[][] points;
        int expected;

        TestCase(String name, int[][] points, int expected) {
            this.name = name;
            this.points = points;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 01: Ninja's Training (Coding Ninjas / AtCoder Vacation)");
        System.out.println(" Verification Test Suite Across All Paradigms");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. Coding Ninjas Standard Example 1:
            // Day 0: [10, 40, 70], Day 1: [20, 50, 80], Day 2: [30, 60, 90]
            // Optimal: 70 (act 2) + 50 (act 1) + 90 (act 2) = 210
            new TestCase("Standard Ex 1: [[10, 40, 70], [20, 50, 80], [30, 60, 90]]",
                    new int[][]{{10, 40, 70}, {20, 50, 80}, {30, 60, 90}}, 210),

            // 2. Coding Ninjas Standard Example 2:
            // Day 0: [1, 2, 5], Day 1: [3, 1, 1], Day 2: [3, 3, 3]
            // Optimal: 5 (act 2) + 3 (act 0) + 3 (act 1 or 2) = 11
            new TestCase("Standard Ex 2: [[1, 2, 5], [3, 1, 1], [3, 3, 3]]",
                    new int[][]{{1, 2, 5}, {3, 1, 1}, {3, 3, 3}}, 11),

            // 3. Single Day (N = 1): Pick the absolute maximum activity
            new TestCase("Single Day: [[10, 50, 20]]",
                    new int[][]{{10, 50, 20}}, 50),

            // 4. Two Days Alternating:
            // [[10, 20, 30], [30, 20, 10]] -> 30 (act 2) + 30 (act 0) = 60
            new TestCase("Two Days Inversion: [[10, 20, 30], [30, 20, 10]]",
                    new int[][]{{10, 20, 30}, {30, 20, 10}}, 60),

            // 5. Two Days Greedy Trap:
            // [[10, 100, 10], [90, 80, 90]]
            // If we greedily take 100 (act 1), next day we can take 90 (act 0 or 2) -> 190.
            // If we take 10 on day 0, next day max 90 -> 100.
            new TestCase("Two Days High Value: [[10, 100, 10], [90, 80, 90]]",
                    new int[][]{{10, 100, 10}, {90, 80, 90}}, 190),

            // 6. Dominant Activity Trap (Act 0 is huge every day):
            // [[100, 1, 1], [100, 1, 1], [100, 1, 1]]
            // Cannot take act 0 consecutively: 100 (act 0) + 1 (act 1) + 100 (act 0) = 201
            new TestCase("Dominant Activity Trap: [[100, 1, 1] x 3]",
                    new int[][]{{100, 1, 1}, {100, 1, 1}, {100, 1, 1}}, 201),

            // 7. Uniform Equal Grid:
            // [[5, 5, 5], [5, 5, 5], [5, 5, 5], [5, 5, 5]] -> 4 * 5 = 20
            new TestCase("Uniform Equal Grid: [[5, 5, 5] x 4]",
                    new int[][]{{5, 5, 5}, {5, 5, 5}, {5, 5, 5}, {5, 5, 5}}, 20),

            // 8. Monotonically Increasing Activities:
            // [[1, 2, 3], [4, 5, 6], [7, 8, 9]]
            // Optimal: 3 (act 2) + 5 (act 1) + 9 (act 2) = 17
            new TestCase("Strictly Increasing: [[1, 2, 3], [4, 5, 6], [7, 8, 9]]",
                    new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 17),

            // 9. Diagonal Dominance:
            // [[10, 0, 0], [0, 10, 0], [0, 0, 10], [10, 0, 0]]
            // Perfect cyclic sequence: 10 + 10 + 10 + 10 = 40
            new TestCase("Cyclic Diagonal: [[10,0,0],[0,10,0],[0,0,10],[10,0,0]]",
                    new int[][]{{10, 0, 0}, {0, 10, 0}, {0, 0, 10}, {10, 0, 0}}, 40),

            // 10. Zig-zag alternating between act 0 and act 1:
            // [[50, 40, 10], [40, 50, 10], [50, 40, 10], [40, 50, 10]] -> 50 + 50 + 50 + 50 = 200
            new TestCase("Zig-Zag Two Best: 4 days",
                    new int[][]{{50, 40, 10}, {40, 50, 10}, {50, 40, 10}, {40, 50, 10}}, 200),

            // 11. Large Array Stress Test (100 days)
            buildLargeTestCase()
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int n = tc.points.length;

            int userOptRes = ninjaTrainingUserSpaceOptimized(n, tc.points);
            int canonOptRes = ninjaTrainingCanonicalSpaceOptimized(n, tc.points);
            int userTabRes = ninjaTrainingUserTabulation(n, tc.points);
            int userMemoRes = ninjaTrainingUserMemoization(n, tc.points);
            TrainingPlanResult reconRes = ninjaTrainingWithReconstruction(n, tc.points);

            boolean passUserOpt = (userOptRes == tc.expected);
            boolean passCanonOpt = (canonOptRes == tc.expected);
            boolean passUserTab = (userTabRes == tc.expected);
            boolean passUserMemo = (userMemoRes == tc.expected);
            boolean passRecon = (reconRes.maxPoints == tc.expected);

            boolean passRecurse = true;
            if (n <= 12) {
                int recurseRes = ninjaTrainingUserRecursion(n, tc.points);
                passRecurse = (recurseRes == tc.expected);
            }

            boolean allPass = passUserOpt && passCanonOpt && passUserTab && passUserMemo && passRecon && passRecurse;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-48s => Result: %d%n", (i + 1), tc.name, userOptRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-48s => Expected: %d, Got: UserOpt=%d, Canon=%d, Tab=%d, Memo=%d, Recon=%d%n",
                        (i + 1), tc.name, tc.expected, userOptRes, canonOptRes, userTabRes, userMemoRes, reconRes.maxPoints);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces for demonstration
        ninjaTrainingWithTrace(new int[][]{{10, 40, 70}, {20, 50, 80}, {30, 60, 90}});
        ninjaTrainingWithTrace(new int[][]{{1, 2, 5}, {3, 1, 1}, {3, 3, 3}});
    }

    private static TestCase buildLargeTestCase() {
        int n = 100;
        int[][] pts = new int[n][3];
        // Alternates [10, 2, 1] on even days and [2, 10, 1] on odd days
        // Best schedule: act 0 on even days (10), act 1 on odd days (10)
        // Total = 100 * 10 = 1000
        for (int i = 0; i < n; i++) {
            if (i % 2 == 0) {
                pts[i] = new int[]{10, 2, 1};
            } else {
                pts[i] = new int[]{2, 10, 1};
            }
        }
        return new TestCase("Large Test: 100 Days Alternating Matrix", pts, 1000);
    }
}
