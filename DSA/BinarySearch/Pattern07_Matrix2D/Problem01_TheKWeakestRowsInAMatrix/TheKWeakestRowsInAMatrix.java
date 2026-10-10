import java.util.*;

/**
 * Problem 13: The K Weakest Rows in a Matrix (LeetCode 1337)
 * Pattern: Binary Search on Monotonic Row + Multi-Key Ranking (Sorting / Heap / Streams)
 *
 * Approaches Implemented:
 * 1. kWeakestRowsUserStream : Binary Search + Java 8 Streams (User's Solution)
 * 2. kWeakestRowsMaxHeap    : Binary Search + Max-Heap of size k (O(m log n + m log k) - Optimal for k << m)
 * 3. kWeakestRows2DArray    : Binary Search + Primitive 2D Array Sort (O(m log n + m log m))
 * 4. kWeakestRowsBitPacking : Binary Search + Integer Math Packing (O(m log n + m log m) - 1ms Fastest)
 * 5. kWeakestRowsVerticalScan : Column-by-Column Vertical Scan (O(m * n) - No Sorting)
 */
public class TheKWeakestRowsInAMatrix {

    // Helper Pair class used in User's Stream Solution
    static class Pair {
        int row; // holds row index i
        int col; // holds last soldier index or soldier count

        public Pair(int r, int c) {
            this.row = r;
            this.col = c;
        }
    }

    // ==========================================
    // Approach 1: User's Binary Search + Stream
    // ==========================================
    public static int[] kWeakestRowsUserStream(int[][] mat, int k) {
        ArrayList<Pair> list = new ArrayList<>();

        for (int i = 0; i < mat.length; i++) {
            int idx = getLastSol(mat[i]);
            list.add(new Pair(i, idx));
        }

        return list.stream()
                .sorted((a, b) -> a.col != b.col
                        ? Integer.compare(a.col, b.col)
                        : Integer.compare(a.row, b.row))
                .limit(k)
                .mapToInt(r -> r.row)
                .toArray();
    }

    // User's binary search for the last 1
    private static int getLastSol(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == 0) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return high; // index of last soldier (-1 if no soldiers)
    }

    // =========================================================================
    // Approach 2: Binary Search + Max-Heap of Size k (Interview Optimal k << m)
    // Time: O(m log n + m log k), Space: O(k)
    // =========================================================================
    public static int[] kWeakestRowsMaxHeap(int[][] mat, int k) {
        int m = mat.length;

        // Max-Heap: strongest row at top.
        // Evicts rows with more soldiers, or same soldiers with larger row index.
        PriorityQueue<int[]> maxHeap = new PriorityQueue<>((a, b) -> {
            if (a[0] != b[0]) {
                return Integer.compare(b[0], a[0]); // higher soldier count first
            }
            return Integer.compare(b[1], a[1]);     // higher row index first
        });

        for (int i = 0; i < m; i++) {
            int soldiers = countSoldiers(mat[i]);
            maxHeap.offer(new int[]{soldiers, i});
            if (maxHeap.size() > k) {
                maxHeap.poll(); // evict the strongest
            }
        }

        int[] result = new int[k];
        // Poll from maxHeap gives strongest to weakest, so fill array backwards
        for (int i = k - 1; i >= 0; i--) {
            result[i] = maxHeap.poll()[1];
        }
        return result;
    }

    // Standard binary search for soldier count (returns count in [0, row.length])
    private static int countSoldiers(int[] row) {
        int low = 0;
        int high = row.length - 1;

        // Binary search for the first 0
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (row[mid] == 1) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return low; // low is the index of first 0 == count of 1s
    }

    // =========================================================================
    // Approach 3: Binary Search + 2D Primitive Array Sort
    // Time: O(m log n + m log m), Space: O(m)
    // =========================================================================
    public static int[] kWeakestRows2DArray(int[][] mat, int k) {
        int m = mat.length;
        int[][] rows = new int[m][2]; // [soldiers, rowIndex]

        for (int i = 0; i < m; i++) {
            rows[i][0] = countSoldiers(mat[i]);
            rows[i][1] = i;
        }

        Arrays.sort(rows, (a, b) -> {
            if (a[0] != b[0]) return Integer.compare(a[0], b[0]);
            return Integer.compare(a[1], b[1]);
        });

        int[] result = new int[k];
        for (int i = 0; i < k; i++) {
            result[i] = rows[i][1];
        }
        return result;
    }

    // =========================================================================
    // Approach 4: Binary Search + Bit/Math Packing (Ultra-Fast 1ms)
    // Time: O(m log n + m log m), Space: O(m)
    // =========================================================================
    public static int[] kWeakestRowsBitPacking(int[][] mat, int k) {
        int m = mat.length;
        int[] encoded = new int[m];

        for (int i = 0; i < m; i++) {
            int soldiers = countSoldiers(mat[i]);
            // Since m <= 100, multiplying by 1000 guarantees soldier count dominates
            encoded[i] = soldiers * 1000 + i;
        }

        Arrays.sort(encoded);

        int[] result = new int[k];
        for (int i = 0; i < k; i++) {
            result[i] = encoded[i] % 1000;
        }
        return result;
    }

    // =========================================================================
    // Approach 5: Vertical Scan (No Sorting)
    // Time: O(m * n), Space: O(m)
    // =========================================================================
    public static int[] kWeakestRowsVerticalScan(int[][] mat, int k) {
        int m = mat.length;
        int n = mat[0].length;
        int[] result = new int[k];
        boolean[] visited = new boolean[m];
        int count = 0;

        // Scan column by column from left to right
        for (int c = 0; c < n && count < k; c++) {
            for (int r = 0; r < m && count < k; r++) {
                if (!visited[r] && mat[r][c] == 0) {
                    result[count++] = r;
                    visited[r] = true;
                }
            }
        }

        // Add rows that have only 1s
        for (int r = 0; r < m && count < k; r++) {
            if (!visited[r]) {
                result[count++] = r;
                visited[r] = true;
            }
        }

        return result;
    }

    // =========================================================================
    // Approach 6: Traditional Collections.sort + Extraction For-Loop (No Streams)
    // Time: O(m log n + m log m), Space: O(m)
    // =========================================================================
    public static int[] kWeakestRowsTraditionalLoopSort(int[][] mat, int k) {
        ArrayList<Pair> list = new ArrayList<>();

        for (int i = 0; i < mat.length; i++) {
            int soldiers = countSoldiers(mat[i]);
            list.add(new Pair(i, soldiers));
        }

        // Traditional Collections.sort with compound comparator
        Collections.sort(list, (a, b) -> {
            if (a.col != b.col) {
                return Integer.compare(a.col, b.col); // primary key: soldier count
            }
            return Integer.compare(a.row, b.row);     // secondary key: row index
        });

        // Traditional for-loop to extract top k (replaces .limit(k).mapToInt(...).toArray())
        int[] result = new int[k];
        for (int i = 0; i < k; i++) {
            result[i] = list.get(i).row;
        }
        return result;
    }

    // =========================================================================
    // Approach 7: Pure Nested Loops - Partial Selection Sort (No Sort Library)
    // Time: O(m log n + k * m), Space: O(m)
    // =========================================================================
    public static int[] kWeakestRowsPartialSelectionSort(int[][] mat, int k) {
        int m = mat.length;
        ArrayList<Pair> list = new ArrayList<>();

        for (int i = 0; i < m; i++) {
            int soldiers = countSoldiers(mat[i]);
            list.add(new Pair(i, soldiers));
        }

        int[] result = new int[k];

        // Outer loop runs ONLY k times
        for (int i = 0; i < k; i++) {
            int minIdx = i;

            // Inner loop searches for the weakest element in the remaining unsorted subarray
            for (int j = i + 1; j < list.size(); j++) {
                Pair candidate = list.get(j);
                Pair currentMin = list.get(minIdx);

                // Check if candidate is weaker than currentMin
                boolean isCandidateWeaker = (candidate.col != currentMin.col)
                        ? (candidate.col < currentMin.col)
                        : (candidate.row < currentMin.row);

                if (isCandidateWeaker) {
                    minIdx = j;
                }
            }

            // Swap weakest element to position i
            Pair temp = list.get(i);
            list.set(i, list.get(minIdx));
            list.set(minIdx, temp);

            result[i] = list.get(i).row;
        }

        return result;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void kWeakestRowsWithTrace(int[][] mat, int k) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Matrix Dimensions: " + mat.length + " x " + mat[0].length + ", k = " + k);

        List<int[]> rowData = new ArrayList<>();
        for (int i = 0; i < mat.length; i++) {
            int soldiers = countSoldiers(mat[i]);
            rowData.add(new int[]{soldiers, i});
            System.out.printf("Row %2d: %s -> Soldiers: %d%n",
                    i, Arrays.toString(mat[i]), soldiers);
        }

        rowData.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));

        System.out.println("\nSorted by (Soldiers ASC, RowIndex ASC):");
        for (int i = 0; i < rowData.size(); i++) {
            String mark = (i < k) ? "<- WEAKEST TOP " + k : "";
            System.out.printf("  Rank %2d: Row %2d (Soldiers: %d) %s%n",
                    i + 1, rowData.get(i)[1], rowData.get(i)[0], mark);
        }

        int[] result = new int[k];
        for (int i = 0; i < k; i++) result[i] = rowData.get(i)[1];
        System.out.println("Final Result: " + Arrays.toString(result));
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Comprehensive Test Suite & Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: The K Weakest Rows in a Matrix (LeetCode 1337)");
        System.out.println("=================================================================");

        // Define Test Cases
        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[][]{
                    {1, 1, 0, 0, 0},
                    {1, 1, 1, 1, 0},
                    {1, 0, 0, 0, 0},
                    {1, 1, 0, 0, 0},
                    {1, 1, 1, 1, 1}
                },
                3,
                new int[]{2, 0, 3}
            ),

            // Test 2: LeetCode Example 2 (Ties on soldier counts)
            new TestCase(
                "LeetCode Example 2 - Multiple Ties",
                new int[][]{
                    {1, 0, 0, 0},
                    {1, 1, 1, 1},
                    {1, 0, 0, 0},
                    {1, 0, 0, 0}
                },
                2,
                new int[]{0, 2}
            ),

            // Test 3: All rows have 0 soldiers
            new TestCase(
                "All 0s (No Soldiers Anywhere)",
                new int[][]{
                    {0, 0, 0},
                    {0, 0, 0},
                    {0, 0, 0}
                },
                2,
                new int[]{0, 1}
            ),

            // Test 4: All rows have all soldiers (all 1s)
            new TestCase(
                "All 1s (All Soldiers Everywhere)",
                new int[][]{
                    {1, 1, 1},
                    {1, 1, 1},
                    {1, 1, 1}
                },
                3,
                new int[]{0, 1, 2}
            ),

            // Test 5: k = 1 (Single weakest row)
            new TestCase(
                "k = 1 (Find Absolute Weakest Row)",
                new int[][]{
                    {1, 1, 1, 0},
                    {1, 0, 0, 0},
                    {1, 1, 0, 0}
                },
                1,
                new int[]{1}
            ),

            // Test 6: k = m (Return all rows ordered)
            new TestCase(
                "k = m (Select All Rows)",
                new int[][]{
                    {1, 1, 1},
                    {1, 0, 0},
                    {1, 1, 0}
                },
                3,
                new int[]{1, 2, 0}
            ),

            // Test 7: 2x2 Minimal Matrix
            new TestCase(
                "2x2 Minimal Matrix",
                new int[][]{
                    {1, 0},
                    {0, 0}
                },
                1,
                new int[]{1}
            ),

            // Test 8: Reverse Sorted Matrix
            new TestCase(
                "Strictly Decreasing Soldier Order",
                new int[][]{
                    {1, 1, 1, 1},
                    {1, 1, 1, 0},
                    {1, 1, 0, 0},
                    {1, 0, 0, 0}
                },
                3,
                new int[]{3, 2, 1}
            ),

            // Test 9: Already Sorted Matrix
            new TestCase(
                "Already Weakest to Strongest",
                new int[][]{
                    {0, 0, 0},
                    {1, 0, 0},
                    {1, 1, 0},
                    {1, 1, 1}
                },
                4,
                new int[]{0, 1, 2, 3}
            ),

            // Test 10: Tall Matrix (m > n)
            new TestCase(
                "Tall Matrix (6 rows x 2 cols)",
                new int[][]{
                    {1, 1},
                    {1, 0},
                    {0, 0},
                    {1, 1},
                    {0, 0},
                    {1, 0}
                },
                4,
                new int[]{2, 4, 1, 5}
            ),

            // Test 11: Wide Matrix (n > m)
            new TestCase(
                "Wide Matrix (2 rows x 6 cols)",
                new int[][]{
                    {1, 1, 1, 1, 0, 0},
                    {1, 1, 0, 0, 0, 0}
                },
                2,
                new int[]{1, 0}
            ),

            // Test 12: Identical Soldier Counts Across 5 Rows
            new TestCase(
                "Identical Soldier Counts (Pure Tie Break on Index)",
                new int[][]{
                    {1, 1, 0},
                    {1, 1, 0},
                    {1, 1, 0},
                    {1, 1, 0},
                    {1, 1, 0}
                },
                3,
                new int[]{0, 1, 2}
            )
        };

        // Run Trace on Example 1
        kWeakestRowsWithTrace(testCases[0].mat, testCases[0].k);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int[] resUserStream = kWeakestRowsUserStream(tc.mat, tc.k);
            int[] resMaxHeap    = kWeakestRowsMaxHeap(tc.mat, tc.k);
            int[] res2DArray    = kWeakestRows2DArray(tc.mat, tc.k);
            int[] resBitPacking = kWeakestRowsBitPacking(tc.mat, tc.k);
            int[] resVertical   = kWeakestRowsVerticalScan(tc.mat, tc.k);
            int[] resTradSort   = kWeakestRowsTraditionalLoopSort(tc.mat, tc.k);
            int[] resSelectSort = kWeakestRowsPartialSelectionSort(tc.mat, tc.k);

            boolean match1 = Arrays.equals(resUserStream, tc.expected);
            boolean match2 = Arrays.equals(resMaxHeap, tc.expected);
            boolean match3 = Arrays.equals(res2DArray, tc.expected);
            boolean match4 = Arrays.equals(resBitPacking, tc.expected);
            boolean match5 = Arrays.equals(resVertical, tc.expected);
            boolean match6 = Arrays.equals(resTradSort, tc.expected);
            boolean match7 = Arrays.equals(resSelectSort, tc.expected);

            boolean allPassed = match1 && match2 && match3 && match4 && match5 && match6 && match7;

            if (allPassed) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-52s | Expected: %s | Got: %s%n",
                        i + 1, tc.name, Arrays.toString(tc.expected), Arrays.toString(resUserStream));
            } else {
                System.out.printf("[FAIL] Test %2d: %-52s%n", i + 1, tc.name);
                System.out.println("  Expected:      " + Arrays.toString(tc.expected));
                System.out.println("  User Stream:   " + Arrays.toString(resUserStream) + " -> " + match1);
                System.out.println("  Max Heap:      " + Arrays.toString(resMaxHeap) + " -> " + match2);
                System.out.println("  2D Array Sort: " + Arrays.toString(res2DArray) + " -> " + match3);
                System.out.println("  Bit Packing:   " + Arrays.toString(resBitPacking) + " -> " + match4);
                System.out.println("  Vertical Scan: " + Arrays.toString(resVertical) + " -> " + match5);
            }
        }

        System.out.println("=================================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[][] mat;
        int k;
        int[] expected;

        public TestCase(String name, int[][] mat, int k, int[] expected) {
            this.name = name;
            this.mat = mat;
            this.k = k;
            this.expected = expected;
        }
    }
}
