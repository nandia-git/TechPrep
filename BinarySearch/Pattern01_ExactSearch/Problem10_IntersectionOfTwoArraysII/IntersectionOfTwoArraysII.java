import java.util.*;

/**
 * Problem 6: Intersection of Two Arrays II (LeetCode 350)
 *
 * Approaches Implemented:
 * 1. intersectBinarySearch : Binary search with shifting startIndex (User's solution)
 * 2. intersectTwoPointers  : Sort both + Two pointers linear scan (O(1) space)
 * 3. intersectHashMap      : Frequency Map (O(m + n) time, O(min(m, n)) space) -> OPTIMAL GENERAL
 * 4. intersectCounting     : Direct addressing array (O(m + n) time, O(U) space)
 */
public class IntersectionOfTwoArraysII {

    /**
     * Approach 1: Binary Search with Shifting Start Index (User's Code)
     *
     * In Intersection II, matching elements must not be reused.
     * When nums1[i] matches nums2 at 'idx', we advance startIndex = idx + 1.
     * Because both arrays are sorted, matching indices never move backward.
     *
     * Time Complexity:  O(m log m + n log n + n log m)
     * Space Complexity: O(k) for output list
     */
    public static int[] intersectBinarySearch(int[] nums1, int[] nums2) {
        int[] a = nums1.clone();
        int[] b = nums2.clone();

        // Ensure a is larger and b is smaller
        if (a.length < b.length) {
            int[] temp = b;
            b = a;
            a = temp;
        }

        Arrays.sort(a);
        Arrays.sort(b);

        List<Integer> list = new ArrayList<>();
        int startIndex = 0;

        for (int i = 0; i < a.length; i++) {
            int num = a[i];
            int idx = existInArray(num, b, startIndex);
            if (idx != -1) {
                list.add(num);
                startIndex = idx + 1; // Consume this element
            }
        }

        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Lower Bound Binary Search Helper.
     * Searches for the first occurrence of x in nums starting from 'start'.
     */
    public static int existInArray(int x, int[] nums, int start) {
        if (start >= nums.length) return -1;

        int low = start;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= x) {
                high = mid;      // mid could be first occurrence -> keep mid
            } else {
                low = mid + 1;   // eliminate left
            }
        }

        if (low < nums.length && nums[low] == x) {
            return low;
        }
        return -1;
    }

    /**
     * Approach 2: Sorting + Two Pointers (Optimal when O(1) extra space is required)
     *
     * Time Complexity:  O(m log m + n log n)
     * Space Complexity: O(1) auxiliary space
     */
    public static int[] intersectTwoPointers(int[] nums1, int[] nums2) {
        int[] a = nums1.clone();
        int[] b = nums2.clone();
        Arrays.sort(a);
        Arrays.sort(b);

        List<Integer> ans = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                ans.add(a[i]);
                i++;
                j++; // Advance both pointers on match
            } else if (a[i] < b[j]) {
                i++;
            } else {
                j++;
            }
        }

        int[] res = new int[ans.size()];
        for (int k = 0; k < ans.size(); k++) res[k] = ans.get(k);
        return res;
    }

    /**
     * Approach 3: HashMap Frequency Counting (Best General-Purpose Solution)
     *
     * Time Complexity:  O(m + n)
     * Space Complexity: O(min(m, n))
     */
    public static int[] intersectHashMap(int[] nums1, int[] nums2) {
        // Build map for the smaller array to save space
        if (nums1.length > nums2.length) {
            return intersectHashMap(nums2, nums1);
        }

        Map<Integer, Integer> counts = new HashMap<>();
        for (int num : nums1) {
            counts.put(num, counts.getOrDefault(num, 0) + 1);
        }

        List<Integer> ans = new ArrayList<>();
        for (int num : nums2) {
            int count = counts.getOrDefault(num, 0);
            if (count > 0) {
                ans.add(num);
                counts.put(num, count - 1);
            }
        }

        int[] res = new int[ans.size()];
        for (int i = 0; i < ans.size(); i++) res[i] = ans.get(i);
        return res;
    }

    /**
     * Approach 4: Counting Array (For bounded values [0, 1000])
     *
     * Time Complexity:  O(m + n)
     * Space Complexity: O(U) where U = 1001
     */
    public static int[] intersectCounting(int[] nums1, int[] nums2) {
        int[] count = new int[1001];
        for (int num : nums1) {
            if (num >= 0 && num <= 1000) {
                count[num]++;
            }
        }

        List<Integer> ans = new ArrayList<>();
        for (int num : nums2) {
            if (num >= 0 && num <= 1000 && count[num] > 0) {
                ans.add(num);
                count[num]--;
            }
        }

        int[] res = new int[ans.size()];
        for (int i = 0; i < ans.size(); i++) res[i] = ans.get(i);
        return res;
    }

    /**
     * Default method delegating to Binary Search solution.
     */
    public static int[] intersect(int[] nums1, int[] nums2) {
        return intersectBinarySearch(nums1, nums2);
    }

    /**
     * Visual execution trace for Binary Search approach.
     */
    public static int[] intersectWithTrace(int[] nums1, int[] nums2) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for Intersection II via Binary Search");
        System.out.println("nums1: " + Arrays.toString(nums1));
        System.out.println("nums2: " + Arrays.toString(nums2));

        int[] a = nums1.clone();
        int[] b = nums2.clone();
        if (a.length < b.length) {
            int[] temp = b;
            b = a;
            a = temp;
        }

        Arrays.sort(a);
        Arrays.sort(b);
        System.out.println("Sorted larger (a) : " + Arrays.toString(a));
        System.out.println("Sorted smaller (b): " + Arrays.toString(b));
        System.out.println("--------------------------------------------------");

        List<Integer> list = new ArrayList<>();
        int startIndex = 0;

        for (int i = 0; i < a.length; i++) {
            int num = a[i];
            System.out.printf("Checking a[%d] = %d against b in range [%d, %d]:%n",
                    i, num, startIndex, b.length - 1);

            int idx = existInArray(num, b, startIndex);
            if (idx != -1) {
                list.add(num);
                System.out.printf("  -> FOUND at b[%d] = %d! Add %d to result. Advance startIndex to %d.%n",
                        idx, b[idx], num, idx + 1);
                startIndex = idx + 1;
            } else {
                System.out.printf("  -> NOT FOUND in range [%d, %d]. startIndex remains %d.%n",
                        startIndex, b.length - 1, startIndex);
            }
        }

        int[] result = list.stream().mapToInt(Integer::intValue).toArray();
        System.out.println("Final Result: " + Arrays.toString(result));
        System.out.println("--------------------------------------------------\n");
        return result;
    }

    /**
     * Helper to compare two arrays as multisets (sorted equality).
     */
    private static boolean multisetsEqual(int[] a, int[] b) {
        int[] sortedA = a.clone();
        int[] sortedB = b.clone();
        Arrays.sort(sortedA);
        Arrays.sort(sortedB);
        return Arrays.equals(sortedA, sortedB);
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int[] nums1;
        int[] nums2;
        int[] expected;

        TestCase(String description, int[] nums1, int[] nums2, int[] expected) {
            this.description = description;
            this.nums1 = nums1;
            this.nums2 = nums2;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" PROBLEM 6: INTERSECTION OF TWO ARRAYS II (TEST)  ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1 (duplicate 2s)",
                    new int[]{1, 2, 2, 1}, new int[]{2, 2}, new int[]{2, 2}),
            new TestCase("LeetCode Example 2 (multi-elements)",
                    new int[]{4, 9, 5}, new int[]{9, 4, 9, 8, 4}, new int[]{4, 9}),

            // Heavy duplicates with unequal counts
            new TestCase("Unequal duplicate counts (3 vs 5 occurrences of 3)",
                    new int[]{3, 3, 3}, new int[]{3, 3, 3, 3, 3}, new int[]{3, 3, 3}),
            new TestCase("Multiple duplicated numbers",
                    new int[]{1, 1, 2, 2, 3, 3}, new int[]{1, 2, 2, 2, 3}, new int[]{1, 2, 2, 3}),

            // Disjoint & Identical
            new TestCase("Disjoint arrays (no intersection)",
                    new int[]{1, 2, 3}, new int[]{4, 5, 6}, new int[]{}),
            new TestCase("Identical arrays",
                    new int[]{1, 2, 3}, new int[]{1, 2, 3}, new int[]{1, 2, 3}),

            // Single Element Cases
            new TestCase("Single element match", new int[]{5}, new int[]{5}, new int[]{5}),
            new TestCase("Single element non-match", new int[]{5}, new int[]{6}, new int[]{}),

            // Empty Array Cases
            new TestCase("One empty array", new int[]{}, new int[]{1, 2}, new int[]{}),

            // Imbalanced Array Sizes (m << n)
            new TestCase("Imbalanced sizes (2 vs 8 elements)",
                    new int[]{2, 4}, new int[]{1, 2, 2, 3, 4, 5, 6, 7}, new int[]{2, 4})
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            int[] resBS = intersectBinarySearch(t.nums1, t.nums2);
            int[] resTP = intersectTwoPointers(t.nums1, t.nums2);
            int[] resHM = intersectHashMap(t.nums1, t.nums2);

            boolean passBS = multisetsEqual(resBS, t.expected);
            boolean passTP = multisetsEqual(resTP, t.expected);
            boolean passHM = multisetsEqual(resHM, t.expected);

            boolean allPass = passBS && passTP && passHM;
            if (allPass) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  nums1   : %s%n", Arrays.toString(t.nums1));
            System.out.printf("  nums2   : %s%n", Arrays.toString(t.nums2));
            System.out.printf("  Expected: %s%n", Arrays.toString(t.expected));
            System.out.printf("  Actual  : BS = %s | TwoPointers = %s | HashMap = %s%n",
                    Arrays.toString(resBS), Arrays.toString(resTP), Arrays.toString(resHM));
            System.out.printf("  Status  : %s%n%n", allPass ? "[PASS - ALL APPROACHES MATCH]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        System.out.println("Visualizing Binary Search approach on LeetCode Example 1:");
        intersectWithTrace(new int[]{1, 2, 2, 1}, new int[]{2, 2});
    }
}
