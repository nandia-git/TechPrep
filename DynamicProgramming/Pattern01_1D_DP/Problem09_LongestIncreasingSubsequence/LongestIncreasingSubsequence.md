# Problem 09: Longest Increasing Subsequence (LeetCode 300 - Medium)

---

## 1. Problem Statement & Rules

Given an integer array `nums`, return the length of the **longest strictly increasing subsequence**.

A **subsequence** is a sequence that can be derived from an array by deleting some or no elements without changing the order of the remaining elements.

### Constraints
- `1 <= nums.length <= 2500`
- `-10^4 <= nums[i] <= 10^4`

### Follow-up
- Can you come up with an algorithm that runs in `O(n log n)` time complexity?

### Examples

| Example | Input `nums` | Output | Explanation |
|---|---|---|---|
| **Ex 1** | `[10, 9, 2, 5, 3, 7, 101, 18]` | **`4`** | The longest increasing subsequence is `[2, 3, 7, 101]` (or `[2, 5, 7, 101]`, `[2, 3, 7, 18]`). |
| **Ex 2** | `[0, 1, 0, 3, 2, 3]` | **`4`** | The LIS is `[0, 1, 2, 3]`. |
| **Ex 3** | `[7, 7, 7, 7, 7, 7, 7]` | **`1`** | Since the sequence must be **strictly** increasing, duplicates cannot be included. |

---

## 2. Core Mental Model & Algorithmic Mechanics

### 1. What Defines a Valid Transition?
At each index `i`, we have two fundamental choices:
1. **Exclude `nums[i]` (Not Take):** Skip `nums[i]`; the previous element in our subsequence remains unchanged.
2. **Include `nums[i]` (Take):** Valid **only if** `nums[i] > nums[prevIndex]` (or if no previous element has been chosen yet, i.e., `prevIndex == -1`). If taken, the length increments by `1`, and `nums[i]` becomes the new previous element for future indices.

```text
                                (index = 0, prev = -1)
                                   /                 \
                     NOT TAKE     /                   \    TAKE (nums[0] = 10)
                                 v                     v
                      (index = 1, prev = -1)     (index = 1, prev = 0 [val 10])
                             /        \                 /         \
                 NOT TAKE   /          \ TAKE (9) NOT TAKE/       \ TAKE (9 > 10? FALSE!)
                           v            v                v         x
                     (idx 2, prev -1) (idx 2, prev 1) (idx 2, prev 0)
```

### 2. State Tuple & Coordinate Shift
In top-down recursion or 2D DP, our state is defined by the pair:
```text
(index, prevIndex)
```
- `index` ranges from `0` to `n - 1`.
- `prevIndex` ranges from `-1` to `n - 1`.

Because array indices cannot be negative, we apply a **coordinate shift of +1** to `prevIndex`:
```text
Coordinate Shift:
prevIndex = -1  ==>  j = 0  (represents "no previous element chosen")
prevIndex = 0   ==>  j = 1  (represents nums[0])
prevIndex = k   ==>  j = k + 1
```

Thus, our 2D DP table dimension is:
```text
dp[n + 1][n + 1]
dp[index][prevIndex + 1] = max length of LIS starting from 'index' with preceding element 'prevIndex'
```

---

## 3. Deep Walkthrough of User's Solution

The user derived the complete classical 3-stage dynamic programming progression:

### Stage 1: Pure Recursion (Take / Not Take)
```java
public int lis(int index, int prevIndex, int[] nums) {
    if (index == nums.length) return 0;

    int notTake = lis(index + 1, prevIndex, nums);
    int take = 0;
    if (prevIndex == -1 || nums[index] > nums[prevIndex]) {
        take = 1 + lis(index + 1, index, nums);
    }

    return Math.max(notTake, take);
}
```
- **Time Complexity:** `O(2^n)` exponential due to overlapping subproblem branching.
- **Space Complexity:** `O(n)` call stack depth.

---

### Stage 2: 2D Memoization with Coordinate Shift
```java
public int lengthOfLIS(int[] nums) {
    int[][] dp = new int[nums.length][nums.length + 1];
    for (int[] arr : dp) Arrays.fill(arr, -1);
    return lis(0, -1, nums, dp);
}

public int lis(int index, int prevIndex, int[] nums, int[][] dp) {
    if (index == nums.length) return 0;

    if (dp[index][prevIndex + 1] != -1) return dp[index][prevIndex + 1];

    int notTake = lis(index + 1, prevIndex, nums, dp);
    int take = 0;
    if (prevIndex == -1 || nums[index] > nums[prevIndex]) {
        take = 1 + lis(index + 1, index, nums, dp);
    }

    return dp[index][prevIndex + 1] = Math.max(notTake, take);
}
```
- **Time Complexity:** `O(n^2)` states, each taking `O(1)` transition time.
- **Space Complexity:** `O(n^2)` table + `O(n)` recursion stack.

---

### Stage 3: User's 2D Tabulation (Bottom-Up)
```java
public int lengthOfLIS(int[] nums) {
    int n = nums.length;
    int[][] dp = new int[n + 1][n + 1];

    for (int i = n - 1; i >= 0; i--) {
        for (int j = 0; j <= n; j++) {
            int notTake = dp[i + 1][j];
            int take = 0;
            if (j == 0 || nums[i] > nums[j - 1]) {
                take = 1 + dp[i + 1][i + 1];
            }
            dp[i][j] = Math.max(notTake, take);
        }
    }
    return dp[0][0];
}
```

#### Why User's Tabulation Works:
1. `i` iterates backwards from `n - 1` down to `0` because `dp[i]` depends on `dp[i + 1]`.
2. `j` loops from `0` to `n`:
   - When `j == 0`, `prevIndex == -1`, so any `nums[i]` can be taken.
   - When `j > 0`, the previous element is `nums[j - 1]`. If `nums[i] > nums[j - 1]`, taking `nums[i]` transitions to `dp[i + 1][i + 1]` (where `i` is shifted to `i + 1`).
3. Base cases `dp[n][*] = 0` are naturally zero-initialized by the Java runtime.
4. Answer is at `dp[0][0]` (index 0, previous element -1).

---

## 4. Architectural Evolution & Optimizations

### Optimization 1: 2-Row Space Optimization (`O(n)` Space)
Notice that computing row `i` only requires values from row `i + 1`. We do not need the full `(n + 1) * (n + 1)` matrix in memory.

```java
public int lengthOfLIS2Rows(int[] nums) {
    int n = nums.length;
    int[] next = new int[n + 1];
    int[] curr = new int[n + 1];

    for (int i = n - 1; i >= 0; i--) {
        for (int j = 0; j <= n; j++) {
            int notTake = next[j];
            int take = 0;
            if (j == 0 || nums[i] > nums[j - 1]) {
                take = 1 + next[i + 1];
            }
            curr[j] = Math.max(notTake, take);
        }
        System.arraycopy(curr, 0, next, 0, n + 1);
    }
    return next[0];
}
```
- **Time Complexity:** `O(n^2)`
- **Space Complexity:** `O(n)` auxiliary space.

---

### Optimization 2: Canonical 1D Tabulation (`dp[i] = LIS Ending at i`)
In competitive programming and technical interviews, the most standard `O(n^2)` formulation defines:
```text
dp[i] = length of the longest strictly increasing subsequence ending exactly at index i.
```

#### Recurrence:
```text
dp[i] = 1 + max(dp[prev]) for all 0 <= prev < i where nums[prev] < nums[i]
```
If no such `prev` exists, `dp[i] = 1` (a single element is an increasing subsequence of length 1).

```java
public int lengthOfLISTabulation1D(int[] nums) {
    int n = nums.length;
    int[] dp = new int[n];
    Arrays.fill(dp, 1);
    int maxLIS = 1;

    for (int i = 0; i < n; i++) {
        for (int prev = 0; prev < i; prev++) {
            if (nums[prev] < nums[i]) {
                dp[i] = Math.max(dp[i], 1 + dp[prev]);
            }
        }
        maxLIS = Math.max(maxLIS, dp[i]);
    }
    return maxLIS;
}
```
- **Why this formulation is superior to 2D:**
  1. Only `O(n)` memory from the start.
  2. Directly enables **reconstructing and printing the actual LIS sequence**!

---

### Optimization 3: Reconstructing & Printing the Actual LIS
Often in senior interviews, the interviewer asks:  
*"Great, now print the actual subsequence elements that achieve this maximum length."*

We maintain a `parent` (or `prev_idx`) array that records which `prev` provided the optimal value for `dp[i]`.

```java
public List<Integer> printLIS(int[] nums) {
    int n = nums.length;
    int[] dp = new int[n];
    int[] parent = new int[n];
    Arrays.fill(dp, 1);
    for (int i = 0; i < n; i++) parent[i] = i;

    int maxLen = 1;
    int lastIndex = 0;

    for (int i = 0; i < n; i++) {
        for (int prev = 0; prev < i; prev++) {
            if (nums[prev] < nums[i] && 1 + dp[prev] > dp[i]) {
                dp[i] = 1 + dp[prev];
                parent[i] = prev;
            }
        }
        if (dp[i] > maxLen) {
            maxLen = dp[i];
            lastIndex = i;
        }
    }

    // Backtrack using parent pointers
    List<Integer> lis = new ArrayList<>();
    int curr = lastIndex;
    while (parent[curr] != curr) {
        lis.add(nums[curr]);
        curr = parent[curr];
    }
    lis.add(nums[curr]);
    Collections.reverse(lis);
    return lis;
}
```

---

### Optimization 4: Globally Optimal `O(n log n)` Patience Sorting (Binary Search)

This is the algorithm expected in Google / Meta Tier-1 interviews.

#### The Intuition: The Patience Card Game
Imagine dealing cards one by one onto piles on a table:
1. When dealing a card `x`, you may place it on top of the **leftmost pile** whose top card is `>= x` (greedily minimizing pile top values).
2. If no existing pile has a top card `>= x`, start a **new pile** to the right.
3. At the end, the **number of piles created equals the length of the Longest Increasing Subsequence**!

```text
Array: [10, 9, 2, 5, 3, 7, 101, 18]

Step 1: 10  -> Pile 0: [10]                   tails = [10]
Step 2:  9  -> Pile 0: [10, 9] (replaces 10)  tails = [9]
Step 3:  2  -> Pile 0: [10, 9, 2] (replaces 9)tails = [2]
Step 4:  5  -> Pile 1: [5] (new pile)         tails = [2, 5]
Step 5:  3  -> Pile 1: [5, 3] (replaces 5)    tails = [2, 3]
Step 6:  7  -> Pile 2: [7] (new pile)         tails = [2, 3, 7]
Step 7: 101 -> Pile 3: [101] (new pile)       tails = [2, 3, 7, 101]
Step 8: 18  -> Pile 3: [101, 18] (replaces 101)tails = [2, 3, 7, 18]

Final length of tails = 4 (LIS length = 4!)
```

#### Meaning of `tails[len]`:
`tails[i]` stores the **smallest tail element** among all increasing subsequences of length `i + 1` found so far.
Because smaller tails leave more room for future incoming elements to be greater, this greedy choice is strictly optimal.

Crucially: **`tails` is always strictly sorted in ascending order!**  
Therefore, we can find the pile index for `nums[i]` using **Binary Search (Lower Bound: first element `>= nums[i]`)** in `O(log n)` time!

```java
public int lengthOfLISBinarySearch(int[] nums) {
    int[] tails = new int[nums.length];
    int size = 0; // Current number of piles / LIS length

    for (int x : nums) {
        // Binary search for first element >= x (lower_bound)
        int low = 0, high = size - 1;
        int insertIdx = size;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (tails[mid] >= x) {
                insertIdx = mid;
                high = mid - 1; // Look for smaller index on the left
            } else {
                low = mid + 1;
            }
        }

        tails[insertIdx] = x;
        if (insertIdx == size) {
            size++; // Created a new pile!
        }
    }
    return size;
}
```

> **Crucial Caveat:** The final array `tails` represents the smallest ends of subsequences of various lengths. It is **NOT** necessarily a valid subsequence itself (e.g. for `[2, 5, 3, 4]`, `tails` may be `[2, 3, 4]`, but for `[3, 5, 6, 2, 5, 4, 19, 5, 6, 7, 12]`, elements in `tails` might come from different branches). However, its **size** is mathematically guaranteed to equal the exact length of the LIS!

---

## 5. Subtle Pitfalls & Edge Cases

1. **Strictly Increasing vs Non-Decreasing:**
   - Problem requires strictly increasing (`nums[i] > nums[prev]`).
   - If duplicates are present (e.g. `[7, 7, 7]`), `take` condition `nums[i] > nums[prev]` must be strictly false.
   - In Binary Search patience sorting: find first element **`>= x`** (not `> x`). If `>= x` replaces the duplicate, the length does not increment.
2. **Negative Numbers:**
   - Values range down to `-10^4`.
   - Cannot use `0` as an empty sentinel in `tails` or state arrays. Use `-1` as `prevIndex` and coordinate shift `+1`.
3. **Single Element Array:**
   - `nums = [1]`: Base case must immediately return `1`.
4. **Strictly Decreasing Array:**
   - `nums = [5, 4, 3, 2, 1]`: Every element replaces pile 0. Final LIS = `1`.
5. **Coordinate Shift Off-by-One in 2D Tabulation:**
   - `dp[i + 1][i + 1]` in user's tabulation represents setting `prevIndex = i`. The shifted index is `i + 1`. This was correctly handled!

---

## 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **User Recursion** | `O(2^n)` | `O(n)` | Intuitive starting point | TLE on LeetCode (`n > 25`) | Starting explanation only |
| **User 2D Memoization** | `O(n^2)` | `O(n^2)` | Natural transition from recursion | High memory overhead, GC pressure | Good for explaining subproblem DAG |
| **User 2D Tabulation** | `O(n^2)` | `O(n^2)` | No stack overflow, bottom-up order | Allocates large `(n+1) * (n+1)` grid | Great milestone demonstration |
| **2-Row Space Optimized** | `O(n^2)` | `O(n)` | Drops space dimension from user's 2D table | Still `O(n^2)` time | Logical follow-up to user code |
| **Canonical 1D Tabulation** | `O(n^2)` | `O(n)` | Simple code, trivial to print actual LIS | Still `O(n^2)` time | Required baseline for "Print LIS" |
| **Patience Binary Search** | **`O(n log n)`** | **`O(n)`** | **Globally Optimal**, blazing fast, handles `n = 10^5` | Non-intuitive proof, does not directly hold the sequence | **Must-know for SDE-2/3 & Staff** |

---

## 7. Follow-Up Interview Questions & Extensions

1. **Print the Actual LIS Sequence:**
   - Use Canonical 1D Tabulation with `parent[i]` tracking array and backtrack from `lastIndex`.
2. **Count the Number of Longest Increasing Subsequences (LC 673):**
   - Maintain a second array `count[i]` alongside `dp[i]`. If `dp[prev] + 1 == dp[i]`, add `count[prev]` to `count[i]`.
3. **Longest Bitonic Subsequence:**
   - Compute LIS from left-to-right (`lis[i]`) and LDS (longest decreasing subsequence) from right-to-left (`lds[i]`). Maximize `lis[i] + lds[i] - 1`.
4. **Russian Doll Envelopes (LC 354 - Hard):**
   - Given pairs `[width, height]`: Sort widths ascending, and for matching widths sort heights **descending**. Then run `O(n log n)` LIS on heights! Sorting heights descending prevents picking two envelopes with the same width.
