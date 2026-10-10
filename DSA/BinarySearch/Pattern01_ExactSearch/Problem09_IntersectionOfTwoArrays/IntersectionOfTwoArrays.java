import java.util.*;

/**
 * Problem 5: Intersection of Two Arrays (LeetCode 349)
 *
 * Approaches Implemented:
 * 1. intersectionBinarySearch : Sort smaller array + Binary search membership (O(m log m + n log m))
 * 2. intersectionTwoPointers   : Sort both arrays + Two pointer linear scan (O(m log m + n log n), O(1) space)
 * 3. intersectionHashSet       : HashSet membership check (O(m + n) time, O(m + n) space) -> OPTIMAL GENERAL
 * 4. intersectionBoolean       : Direct addressing boolean array (O(m + n) time, O(U) space)
 */
public class IntersectionOfTwoArrays {

    /**
     * Approach 1: Sort + Binary Search (User's Implemented Solution)
     *
     * Swapping ensures we sort the smaller array (m = min(nums1.length, nums2.length)),
     * minimizing both the sorting time and the binary search range.
     *
     * Time Complexity:  O(m log m + n log m) where m <= n
     * Space Complexity: O(k) for output and seen filter
     */
    public static int[] intersectionBinarySearch(int[] nums1, int[] nums2) {
        // Swap to make nums1 the smaller array
        if (nums1.length > nums2.length) {
            int[] temp = nums1;
            nums1 = nums2;
            nums2 = temp;
        }

        int[] sorted1 = nums1.clone();
        Arrays.sort(sorted1);

        Set<Integer> seen = new HashSet<>();
        List<Integer> ans = new ArrayList<>();

        for (int num : nums2) {
            if (!seen.contains(num)) {
                seen.add(num);

                if (existInArray(num, sorted1)) {
                    ans.add(num);
                }
            }
        }

        // Convert List<Integer> to primitive int[] via Stream pipeline.
        // (Alternative without streams for zero overhead:
        //  int[] res = new int[ans.size()];
        //  for (int i = 0; i < ans.size(); i++) res[i] = ans.get(i);
        //  return res;)
        return ans.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Exact Match Binary Search Helper.
     * Searches for value x in sorted array nums.
     */
    public static boolean existInArray(int x, int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == x) {
                return true;
            } else if (nums[mid] > x) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return false;
    }

    /**
     * Approach 2: Sorting + Two Pointers (Optimal when no extra memory is allowed)
     *
     * Time Complexity:  O(m log m + n log n)
     * Space Complexity: O(1) auxiliary space (ignoring output array)
     */
    public static int[] intersectionTwoPointers(int[] nums1, int[] nums2) {
        int[] a = nums1.clone();
        int[] b = nums2.clone();
        Arrays.sort(a);
        Arrays.sort(b);

        List<Integer> ans = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                // Add only unique values
                if (ans.isEmpty() || ans.get(ans.size() - 1) != a[i]) {
                    ans.add(a[i]);
                }
                i++;
                j++;
            } else if (a[i] < b[j]) {
                i++;
            } else {
                j++;
            }
        }

        return ans.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Approach 3: HashSet (Best General-Purpose Solution)
     *
     * Time Complexity:  O(m + n) average
     * Space Complexity: O(m + k)
     */
    public static int[] intersectionHashSet(int[] nums1, int[] nums2) {
        Set<Integer> set1 = new HashSet<>();
        for (int num : nums1) {
            set1.add(num);
        }

        Set<Integer> resultSet = new HashSet<>();
        for (int num : nums2) {
            if (set1.contains(num)) {
                resultSet.add(num);
            }
        }

        return resultSet.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Approach 4: Boolean Array / Direct Addressing (For values in range [0, 1000])
     *
     * Time Complexity:  O(m + n)
     * Space Complexity: O(U) where U = 1001
     */
    public static int[] intersectionBoolean(int[] nums1, int[] nums2) {
        // LeetCode constraints: 0 <= nums1[i], nums2[i] <= 1000
        boolean[] present = new boolean[1001];
        for (int num : nums1) {
            if (num >= 0 && num <= 1000) {
                present[num] = true;
            }
        }

        List<Integer> ans = new ArrayList<>();
        for (int num : nums2) {
            if (num >= 0 && num <= 1000 && present[num]) {
                ans.add(num);
                present[num] = false; // Reset to false to avoid duplicate additions!
            }
        }

        return ans.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Default method delegating to Binary Search solution.
     */
    public static int[] intersection(int[] nums1, int[] nums2) {
        return intersectionBinarySearch(nums1, nums2);
    }

    /**
     * Step-by-step trace helper for Binary Search approach.
     */
    public static int[] intersectionWithTrace(int[] nums1, int[] nums2) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for Intersection via Binary Search");
        System.out.println("nums1: " + Arrays.toString(nums1));
        System.out.println("nums2: " + Arrays.toString(nums2));

        int[] smaller = (nums1.length <= nums2.length) ? nums1.clone() : nums2.clone();
        int[] larger  = (nums1.length <= nums2.length) ? nums2.clone() : nums1.clone();

        Arrays.sort(smaller);
        System.out.println("Sorted smaller array: " + Arrays.toString(smaller));
        System.out.println("Iterating larger array: " + Arrays.toString(larger));
        System.out.println("--------------------------------------------------");

        Set<Integer> seen = new HashSet<>();
        List<Integer> ans = new ArrayList<>();

        for (int num : larger) {
            if (seen.contains(num)) {
                System.out.printf("Num %d already processed -> skip%n", num);
                continue;
            }
            seen.add(num);

            boolean found = existInArray(num, smaller);
            System.out.printf("Binary Search %d in %s -> %s%n",
                    num, Arrays.toString(smaller), found ? "FOUND (Added to intersection)" : "NOT FOUND");
            if (found) {
                ans.add(num);
            }
        }

        int[] result = ans.stream().mapToInt(Integer::intValue).toArray();
        System.out.println("Final Intersection: " + Arrays.toString(result));
        System.out.println("--------------------------------------------------\n");
        return result;
    }

    /**
     * Helper to compare two intersection arrays ignoring order.
     */
    private static boolean setsEqual(int[] a, int[] b) {
        Set<Integer> s1 = new HashSet<>();
        for (int x : a) s1.add(x);
        Set<Integer> s2 = new HashSet<>();
        for (int x : b) s2.add(x);
        return s1.equals(s2);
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
        System.out.println("  PROBLEM 5: INTERSECTION OF TWO ARRAYS (TEST RUN) ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Examples
            new TestCase("LeetCode Example 1", new int[]{1, 2, 2, 1}, new int[]{2, 2}, new int[]{2}),
            new TestCase("LeetCode Example 2", new int[]{4, 9, 5}, new int[]{9, 4, 9, 8, 4}, new int[]{4, 9}),

            // Disjoint & Identical
            new TestCase("Disjoint arrays (no common elements)", new int[]{1, 3, 5}, new int[]{2, 4, 6}, new int[]{}),
            new TestCase("Identical arrays", new int[]{1, 2, 3}, new int[]{1, 2, 3}, new int[]{1, 2, 3}),

            // Single Element Cases
            new TestCase("Single element matching", new int[]{7}, new int[]{7}, new int[]{7}),
            new TestCase("Single element non-matching", new int[]{7}, new int[]{8}, new int[]{}),

            // Empty Cases
            new TestCase("One array empty", new int[]{}, new int[]{1, 2}, new int[]{}),

            // Heavy Duplicates
            new TestCase("Heavy duplicate elements", new int[]{5, 5, 5, 5}, new int[]{5, 5}, new int[]{5}),

            // Imbalanced Sizes (m << n)
            new TestCase("Imbalanced sizes (1 vs 10 elements)",
                    new int[]{6}, new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, new int[]{6}),

            // Negative Numbers
            new TestCase("Arrays with negative numbers",
                    new int[]{-5, -2, 0, 3}, new int[]{-2, 3, 8}, new int[]{-2, 3})
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            int[] resBS = intersectionBinarySearch(t.nums1, t.nums2);
            int[] resTP = intersectionTwoPointers(t.nums1, t.nums2);
            int[] resHS = intersectionHashSet(t.nums1, t.nums2);

            boolean passBS = setsEqual(resBS, t.expected);
            boolean passTP = setsEqual(resTP, t.expected);
            boolean passHS = setsEqual(resHS, t.expected);

            boolean allPass = passBS && passTP && passHS;
            if (allPass) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  nums1   : %s%n", Arrays.toString(t.nums1));
            System.out.printf("  nums2   : %s%n", Arrays.toString(t.nums2));
            System.out.printf("  Expected: %s%n", Arrays.toString(t.expected));
            System.out.printf("  Actual  : BS = %s | TwoPointers = %s | HashSet = %s%n",
                    Arrays.toString(resBS), Arrays.toString(resTP), Arrays.toString(resHS));
            System.out.printf("  Status  : %s%n%n", allPass ? "[PASS - ALL APPROACHES MATCH]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        System.out.println("Visualizing Binary Search approach on LeetCode Example 2:");
        intersectionWithTrace(new int[]{4, 9, 5}, new int[]{9, 4, 9, 8, 4});
    }
}
