# Problem 01: Partition Array Into Two Arrays to Minimize Sum Difference
*LeetCode 2035 (Hard) - Advanced Binary Search: Meet in the Middle*

---

## 1. Problem Statement & Mathematical Formulation

You are given an integer array `nums` of `2 * n` integers.
You need to partition `nums` into two arrays of length **EXACTLY `n`** each to minimize the absolute difference of their sums:
```text
diff = |sum(arr1) - sum(arr2)|
```
Return the minimum possible absolute difference.

### Visual Example:
```text
Input: nums = [3, 9, 7, 3]
Array Length: 2 * n = 4  ===>  n = 2 (each partition must have exactly 2 elements!)

Possible Partitions:
  arr1 = [3, 9] (sum = 12),  arr2 = [7, 3] (sum = 10)  -->  diff = |12 - 10| = 2
  arr1 = [3, 7] (sum = 10),  arr2 = [9, 3] (sum = 12)  -->  diff = |10 - 12| = 2
  arr1 = [3, 3] (sum = 6),   arr2 = [9, 7] (sum = 16)  -->  diff = |6 - 16| = 10

Minimum Absolute Difference = 2
Output: 2
```

### Constraints:
* `1 <= n <= 15` (Total length `2 * n` is between `2` and `30`)
* `-10^7 <= nums[i] <= 10^7` (Values can be negative and up to 10 million!)
* Maximum possible sum can reach `30 * 10^7 = 300,000,000` (300 million).

---

## 2. Why Dynamic Programming FAILS Here (The 2 Fatal Blockers)

In standard subset sum problems (like DP-16 / LeetCode 416), Dynamic Programming works by computing a table `dp[index][sum]`. However, this problem breaks standard DP in two distinct ways:

### Fatal Blocker 1: Massive Sum Range & Negative Numbers
* In classical DP, `arr[i] <= 100` and `totalSum <= 10,000`. A boolean array of size 10,000 takes negligible memory.
* In LeetCode 2035, numbers range from `-10^7` to `10^7`. The sum can reach `300,000,000`.
* Allocating an array of size 300 million in Java requires over **300 MB to 1.2 GB of RAM**, triggering an immediate **Memory Limit Exceeded (MLE)**.
* Even `BigInteger` fails because shifting bits by 300 million requires allocating millions of 64-bit words per step.

### Fatal Blocker 2: The Exact Cardinality Constraint (`k = n`)
* Standard DP only asks: *"Is sum S achievable by ANY subset?"*
* Here, each partition MUST have length **EXACTLY `n`**!
* To track how many elements have been chosen, the DP state must expand to 3 dimensions:
  `dp[index][count_chosen][current_sum]`
* The number of DP states would be:
  `30 * 15 * 300,000,000 ≈ 135,000,000,000` (135 billion operations!).
* This makes DP completely unusable.

---

## 3. The Core Mental Model: Meet in the Middle + Binary Search

### Why Look at "Meet in the Middle"?
Notice the constraint on `n`:
```text
2 * n <= 30   ===>   n <= 15
```
* If we try brute-force generating all subsets of `nums` (length 30):
  `2^30 = 1,073,741,824` (Over 1 billion subsets — **Time Limit Exceeded**).
* But what if we split the array in half into two sub-arrays of length `n = 15`?
  `2^15 = 32,768` (Only ~32 thousand subsets — **Instant, ~2 milliseconds!**).

This massive difference (`10^9` down to `3 * 10^4`) is the classic signature of **Meet in the Middle**.

---

### The 4-Step Algorithmic Blueprint

```text
[ nums: 2 * n elements (e.g. 30) ]
               |
      +--------+--------+
      |                 |
[ Left Half ]     [ Right Half ]
(n = 15 items)    (n = 15 items)
      |                 |
Generate all 2^15  Generate all 2^15
subset sums        subset sums
grouped by count   grouped by count
k = 0..n           k = 0..n
      |                 |
  leftSums[k]       rightSums[n - k]  <-- SORT each bucket!
      |                 |
      +--------+--------+
               |
   For each sum in leftSums[k],
   Binary Search in rightSums[n - k]
   for complement closest to totalSum / 2.0!
```

#### Step 1: Divide the Array in Half
Split `nums` into:
* `left` of size `n`
* `right` of size `n`

#### Step 2: Bucket Subset Sums by Number of Elements Chosen
We cannot just pool all subset sums together, because we must ensure the final partition contains **exactly `n` elements**.
* Create an array of lists: `List<Integer>[] leftSums = new List[n + 1]`.
* `leftSums[k]` stores all subset sums formed by picking **exactly `k` elements** from `left`.
* Create `rightSums[k]` similarly for `right`.
* Using bitmask enumeration from `0` to `(1 << n) - 1`:
  - `Integer.bitCount(mask)` gives how many elements `k` are chosen.
  - The sum of those elements is placed into bucket `k`.

#### Step 3: The Pairing Invariant
If we pick `k` elements from `left`, how many elements MUST we pick from `right`?
```text
k (from left) + count_right = n
count_right = n - k
```
Every valid partition of size `n` is formed by pairing:
```text
an element from leftSums[k]  +  an element from rightSums[n - k]
```

#### Step 4: Binary Search for the Complement
Let `s_left` be a sum from `leftSums[k]`.
We want to pick `s_right` from `rightSums[n - k]` such that the combined sum `s1 = s_left + s_right` is as close as possible to the ideal half:
```text
ideal_s1 = totalSum / 2.0
s_left + s_right ≈ totalSum / 2.0
===>  target_s_right ≈ (totalSum / 2.0) - s_left
```
Since `rightSums[n - k]` is **sorted**, we use **Binary Search** (`Collections.binarySearch`) to find the element in `rightSums[n - k]` closest to `target_s_right`!

---

## 4. Visual Step-by-Step Walkthrough

Let `nums = [3, 9, 7, 3]`.
Total length = 4, so `n = 2`.
Total sum = `3 + 9 + 7 + 3 = 22`.
Ideal half-sum = `22 / 2.0 = 11.0`.

### Halves:
* `left = [3, 9]` (size 2)
* `right = [7, 3]` (size 2)

### Buckets:
#### Left Buckets (`leftSums`):
* `k = 0` (pick 0 elements): `[0]`
* `k = 1` (pick 1 element):  `[3, 9]`
* `k = 2` (pick 2 elements): `[12]`

#### Right Buckets (`rightSums`, sorted):
* `k = 0` (pick 0 elements): `[0]`
* `k = 1` (pick 1 element):  `[3, 7]` (sorted: `3, 7`)
* `k = 2` (pick 2 elements): `[10]`

---

### Pairing Evaluations:

#### Case 1: `k = 0` from Left, `n - k = 2` from Right
* Pick from `leftSums[0]`: `s_left = 0`.
* We need `s_right` from `rightSums[2]` (`[10]`).
* Ideal `s_right = 11.0 - 0 = 11.0`.
* Closest in `[10]` is `10`.
* Combined `s1 = 0 + 10 = 10`.
* `s2 = totalSum - s1 = 22 - 10 = 12`.
* `diff = |10 - 12| = 2`.

#### Case 2: `k = 1` from Left, `n - k = 1` from Right
* Target bucket in right is `rightSums[1] = [3, 7]`.
* Sub-case 2A: `s_left = 3`
  - Ideal `s_right = 11.0 - 3 = 8.0`.
  - Binary search in `[3, 7]` for 8:
    - Closest element is `7`.
  - Combined `s1 = 3 + 7 = 10`.
  - `s2 = 22 - 10 = 12`.
  - `diff = |10 - 12| = 2`.
* Sub-case 2B: `s_left = 9`
  - Ideal `s_right = 11.0 - 9 = 2.0`.
  - Binary search in `[3, 7]` for 2:
    - Closest element is `3`.
  - Combined `s1 = 9 + 3 = 12`.
  - `s2 = 22 - 12 = 10`.
  - `diff = |12 - 10| = 2`.

#### Case 3: `k = 2` from Left, `n - k = 0` from Right
* Pick from `leftSums[2]`: `s_left = 12`.
* Right bucket is `rightSums[0] = [0]`.
* Closest `s_right = 0`.
* Combined `s1 = 12 + 0 = 12`, `s2 = 10`.
* `diff = |12 - 10| = 2`.

**Global Minimum Difference = 2.**

---

## 5. Complete Implementation (Java)

```java
package BinarySearch.Pattern09_HardVariants.Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference;

import java.util.*;

public class PartitionArrayIntoTwoArraysToMinimizeSumDifference {

    public int minimumDifference(int[] nums) {
        int totalLen = nums.length;
        int n = totalLen / 2; // Each partition must contain exactly n elements

        int totalSum = 0;
        for (int x : nums) totalSum += x;

        // 1. Split array into Left and Right halves of size n
        int[] left = Arrays.copyOfRange(nums, 0, n);
        int[] right = Arrays.copyOfRange(nums, n, totalLen);

        // 2. Generate all subset sums grouped by number of elements chosen (k from 0 to n)
        List<Integer>[] leftSums = generateSubsetSums(left, n);
        List<Integer>[] rightSums = generateSubsetSums(right, n);

        // 3. Sort each bucket of rightSums to enable Binary Search
        for (int k = 0; k <= n; k++) {
            Collections.sort(rightSums[k]);
        }

        int minDiff = Integer.MAX_VALUE;

        // 4. Pair k elements from left with (n - k) elements from right
        for (int k = 0; k <= n; k++) {
            List<Integer> leftList = leftSums[k];
            List<Integer> rightList = rightSums[n - k];

            for (int sLeft : leftList) {
                // Ideal target for sRight is (totalSum / 2.0) - sLeft
                double idealRight = (totalSum / 2.0) - sLeft;

                // Binary search for closest element in rightList
                int idx = Collections.binarySearch(rightList, (int) Math.round(idealRight));

                if (idx >= 0) {
                    // Exact match! Difference is as small as mathematically possible
                    int s1 = sLeft + rightList.get(idx);
                    int s2 = totalSum - s1;
                    minDiff = Math.min(minDiff, Math.abs(s1 - s2));
                    if (minDiff == 0) return 0;
                } else {
                    int insertPoint = -(idx + 1);

                    // Candidate 1: First element >= idealRight
                    if (insertPoint < rightList.size()) {
                        int s1 = sLeft + rightList.get(insertPoint);
                        int s2 = totalSum - s1;
                        minDiff = Math.min(minDiff, Math.abs(s1 - s2));
                    }

                    // Candidate 2: Largest element <= idealRight
                    if (insertPoint - 1 >= 0) {
                        int s1 = sLeft + rightList.get(insertPoint - 1);
                        int s2 = totalSum - s1;
                        minDiff = Math.min(minDiff, Math.abs(s1 - s2));
                    }
                }
            }
        }

        return minDiff;
    }

    @SuppressWarnings("unchecked")
    private List<Integer>[] generateSubsetSums(int[] arr, int n) {
        List<Integer>[] buckets = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) {
            buckets[i] = new ArrayList<>();
        }

        int totalSubsets = 1 << n; // 2^n
        for (int mask = 0; mask < totalSubsets; mask++) {
            int count = Integer.bitCount(mask);
            int sum = 0;
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    sum += arr[i];
                }
            }
            buckets[count].add(sum);
        }

        return buckets;
    }
}
```

---

## 6. Complexity Analysis

### Time Complexity: `O(n * 2^n)`
1. **Generating Subset Sums:**
   - Both `left` and `right` have length `n`.
   - Enumerating `2^n` bitmasks takes `O(n * 2^n)` operations.
   - For `n = 15`: `15 * 32,768 ≈ 491,520` operations (~0.5 million).
2. **Sorting Right Buckets:**
   - Bucket `k` has size `C(n, k)`.
   - Sorting all buckets takes `sum(C(n, k) * log(C(n, k))) <= sum(C(n, k) * n) = n * 2^n` operations.
   - For `n = 15`: `~491,520` operations.
3. **Binary Search Matching:**
   - For each element in `leftSums[k]`, we perform binary search on `rightSums[n - k]`.
   - Each binary search takes `O(log(C(n, n - k))) <= O(n)` time.
   - Total binary search time: `sum(C(n, k) * n) = n * 2^n` operations.
4. **Overall Time:**
   - `O(n * 2^n)`.
   - For `n = 15`: Total operations `~ 1.5 * 10^6` (1.5 million operations).
   - In Java, 1.5 million basic operations execute in **under 40 milliseconds**!

### Space Complexity: `O(2^n)`
* Storing all subset sums in `leftSums` and `rightSums` requires `2 * 2^n` integers.
* For `n = 15`, `2 * 32,768 = 65,536` integers.
* Memory consumed: `65,536 * 4 bytes ≈ 262 KB` (Extremely lightweight).

---

## 7. Comparative Paradigm Matrix

| Paradigm | Applicable When | Time Complexity | Space Complexity | Why it Works / Fails for LC 2035 |
|---|---|---|---|---|
| **Brute Force (All Subsets)** | `2 * n <= 20` | `O(2^(2n))` | `O(n)` | ❌ Fails: For `2n = 30`, `2^30 ≈ 10^9` operations causes **TLE**. |
| **0/1 Knapsack DP** | `nums[i] >= 0` and `totalSum <= 10^5`, any subset size | `O(n * totalSum)` | `O(totalSum)` | ❌ Fails: `totalSum = 3 * 10^8` causes **MLE**, and cannot enforce `k = n`. |
| **Meet in the Middle + Binary Search** | `2 * n <= 36`, any element values | `O(n * 2^n)` | `O(2^n)` | 🟢 **Optimal:** `2^15 = 32,768`, runs in **35 ms** and uses **260 KB**. |

---

## 8. Critical Implementation Details & Pitfalls

### 1. The `Collections.binarySearch` Return Value
`Collections.binarySearch(list, key)` returns:
* `index >= 0` if the key is found.
* `-(insertion_point + 1)` if the key is not found.
To get the closest candidates when not found:
```java
int insertPoint = -(idx + 1);
// Candidate 1 (ceiling): element at insertPoint
// Candidate 2 (floor):   element at insertPoint - 1
```
You **must** check both `insertPoint` and `insertPoint - 1` because the ideal target could fall between two elements.

### 2. Floating-Point Target (`totalSum / 2.0`)
Always compute target with floating point (`totalSum / 2.0`) rather than integer division (`totalSum / 2`).
For example, if `totalSum = 7`, `totalSum / 2 = 3`, but ideal is `3.5`.
If you round to 3, you may miss a closer partition. Using `(totalSum / 2.0) - sLeft` gives the exact decimal complement.

### 3. Bitmask Generation
```java
int totalSubsets = 1 << n; // 2^n
for (int mask = 0; mask < totalSubsets; mask++) {
    int count = Integer.bitCount(mask); // Number of elements chosen
    // ...
}
```
`Integer.bitCount(mask)` uses the hardware `POPCNT` instruction on modern CPUs, making subset generation blisteringly fast.
