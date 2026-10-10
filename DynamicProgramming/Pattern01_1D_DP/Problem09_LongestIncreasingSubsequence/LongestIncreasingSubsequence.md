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

This is the canonical algorithm expected in Google, Meta, and Tier-1 Senior/Staff interviews.

---

#### 1. How to Derive the Intuition Naturally in an Interview

Candidates often feel Patience Sorting is a "magical card trick" that you either memorized or failed to invent. In an interview, you do **not** jump directly to playing cards. You derive it organically by analyzing the bottleneck of Dynamic Programming and performing **State Inversion**.

##### Step 1: Identify the DP Bottleneck
In the canonical `O(n^2)` 1D dynamic programming approach:
```text
dp[i] = length of the longest increasing subsequence ending at index i
dp[i] = 1 + max(dp[j])   for all j < i where nums[j] < nums[i]
```
For each element `nums[i]`, we perform an `O(n)` linear scan looking back at all previous elements to answer:
> *"Among all valid subsequences ending before me with a tail value `< nums[i]`, which one has the largest length?"*

To reach `O(n log n)`, that `O(n)` backward query **must become `O(log n)`**. And an `O(log n)` query fundamentally requires **Monotonicity (Sorting) + Binary Search**.

##### Step 2: The Mental Flip — "State Inversion"
Instead of mapping:
```text
index i  --->  length of LIS
```
**Invert the state question:**
```text
length L  --->  what is the BEST ending element (tail)?
```
Suppose we are processing an array and have discovered two different subsequences, both of length `3`:
- Subsequence A: `[2, 5, 8]` (ends with `8`)
- Subsequence B: `[1, 3, 4]` (ends with `4`)

If a future incoming number arrives (say `6`), which of these two length-3 subsequences is better?
- Subsequence A cannot extend (`6 < 8`).
- Subsequence B can easily extend (`6 > 4` to make `[1, 3, 4, 6]`, length `4`).

**The Greedy Invariant:**
> For any given length `L`, smaller tail values are strictly superior to larger tail values because they leave maximum room for future numbers to be greater.

Therefore, we only need to track one value per length:
```text
tails[L] = the MINIMUM ending value of an increasing subsequence of length (L + 1) found so far
```

##### Step 3: Discovering the Free Monotonicity
Check the property of this `tails` array:
- Can `tails[1]` (minimum tail of length 2) ever be smaller than or equal to `tails[0]` (minimum tail of length 1)?
- **No!** Any valid increasing subsequence of length 2 is formed by taking some element `a` and adding `b > a`. Therefore, the tail of length 2 must be strictly greater than the tail of length 1.

Thus, **`tails` is inherently, strictly sorted in ascending order**:
```text
tails[0] < tails[1] < tails[2] < tails[3] < ...
```

##### Step 4: The Binary Search Eureka
Because `tails` is sorted, when a new number `x` arrives:
1. We want to find the longest subsequence that `x` can extend. That means finding the largest index `k` where `tails[k] < x`.
2. Extending it means `x` forms an increasing subsequence of length `k + 2`.
3. Therefore, `x` becomes a candidate tail for length `k + 2`.
4. If `x < tails[k + 1]`, `x` improves (lowers) that tail!

This means we binary search for the **first element in `tails` that is `>= x`** (i.e. `lower_bound`):
- If such an element exists at index `idx`: we replace `tails[idx] = x` (greedily minimizing that tail).
- If no such element exists (all tails are `< x`): `x` extends the longest subsequence found so far, so we append `x` to `tails`!

---

#### 2. The Physical Model: The Patience Card Game

The card game "Patience" is simply a physical manifestation of this exact `tails` array:
1. Deal cards one by one onto piles on a table.
2. When dealing card `x`, place it on top of the **leftmost pile** whose top card is `>= x` (greedily minimizing pile top values).
3. If no existing pile has a top card `>= x`, start a **new pile** to the right.
4. Each pile's top card represents `tails[pile_idx]`.

```text
Array: [10, 9, 2, 5, 3, 7, 101, 18]

Step 1: 10  -> Pile 0: [10]                    tails = [10]
Step 2:  9  -> Pile 0: [10, 9] (replaces 10)   tails = [9]
Step 3:  2  -> Pile 0: [10, 9, 2] (replaces 9) tails = [2]
Step 4:  5  -> Pile 1: [5] (new pile)          tails = [2, 5]
Step 5:  3  -> Pile 1: [5, 3] (replaces 5)     tails = [2, 3]
Step 6:  7  -> Pile 2: [7] (new pile)          tails = [2, 3, 7]
Step 7: 101 -> Pile 3: [101] (new pile)        tails = [2, 3, 7, 101]
Step 8: 18  -> Pile 3: [101, 18] (replaces 101)tails = [2, 3, 7, 18]

Final length of tails = 4 (LIS length = 4!)
```

---

#### 3. Rigorous Proof: Why Number of Piles EQUALS Length of LIS

Let `P` = total number of piles created by the algorithm.  
Let `L` = length of the true Longest Increasing Subsequence.

To prove that `P == L`, we prove two complementary inequalities:
1. `L >= P` (There exists an increasing subsequence of length at least `P`).
2. `L <= P` (No increasing subsequence can have length strictly greater than `P`).

##### Part A: Proving `L >= P` (Constructive Proof via Back-Pointers)
- Whenever card `x` is placed on pile `k` (where `k > 0`):
  - Why did `x` go to pile `k`? Because it was strictly greater than the top card of pile `k - 1` at that exact instant! (If `x` were `<= top(k - 1)`, the rules would have forced `x` onto pile `k - 1` or an earlier pile).
  - Therefore, whenever any card is placed on pile `k`, we can store a pointer from `x` to the current top card of pile `k - 1`.
  - Because that card in pile `k - 1` appeared earlier in `nums` and has a strictly smaller value, that pointer represents a valid increasing transition.
- When all cards are dealt, take the top card of the last pile (`pile P - 1`) and follow its pointers backwards:
  ```text
  top(pile P - 1)  --->  card(pile P - 2)  --->  ...  --->  card(pile 0)
  ```
- This explicitly constructs a valid strictly increasing subsequence of length `P`.
- Since we constructed a valid increasing subsequence of length `P`:
  ```text
  L >= P
  ```

##### Part B: Proving `L <= P` (Pigeonhole Principle & Pile Monotonicity)
- Look at the internal structure of **any single pile**:
  - A card `y` is placed on top of `x` in the same pile **only if `y <= x`**.
  - Since `y` was processed after `x`, `y` appears **later** in the original array than `x`.
- Therefore, within any single pile:
  ```text
  Cards from top to bottom are in NON-DECREASING order of value,
  but in DECREASING order of arrival time (array indices).
  ```
- Now consider **any arbitrary increasing subsequence** `S = [s_1, s_2, ..., s_m]`.
  - In `S`, earlier elements in time must have strictly smaller values: `index(s_a) < index(s_b) => val(s_a) < val(s_b)`.
- **Can any two elements of `S` belong to the same pile?**
  - **NO!** If `s_a` and `s_b` were in the same pile (with `index(s_a) < index(s_b)`):
    - `s_a` arrived first and sits lower down.
    - `s_b` arrived later and sits on top.
    - But pile placement rules dictate `val(s_b) <= val(s_a)`, directly contradicting that `S` is strictly increasing (`val(s_b) > val(s_a)`).
- **Conclusion:** Every element in any strictly increasing subsequence must be drawn from a **different pile**.
- By the **Pigeonhole Principle**:
  If there are `P` piles, and you can pick at most `1` card from each pile, the maximum possible length of any increasing subsequence is `P`:
  ```text
  L <= P
  ```

##### Part C: The Squeeze (Dilworth's Theorem)
```text
L >= P   and   L <= P    ===>    L == P
```
The number of piles created **identically equals** the length of the Longest Increasing Subsequence.  
*(In combinatorial mathematics, this is the algorithmic manifestation of **Dilworth's Theorem**: the size of the maximum antichain equals the minimum chain partition of a partially ordered set).*

---

#### 4. Java Implementation (`O(n log n)` Binary Search)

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

---

#### 5. Common Interview Trap: Does `tails` Store the Actual Subsequence?

> **CRITICAL PITFALL:** The array `tails` at the end does **NOT** necessarily contain the actual LIS sequence!

##### Counterexample:
Take `nums = [2, 5, 3, 4, 1]`:
```text
1. Process 2: tails = [2]
2. Process 5: tails = [2, 5]
3. Process 3: tails = [2, 3]        (3 overwrites 5)
4. Process 4: tails = [2, 3, 4]     (new pile, LIS = 3)
5. Process 1: tails = [1, 3, 4]     (1 overwrites 2)
```
- The final array `tails` is `[1, 3, 4]`.
- But `1` appears at the very end of `nums` (index 4), while `3` and `4` appeared earlier (indices 2 and 3). `[1, 3, 4]` is **not a valid subsequence** in the original ordering of `nums`!
- However, `tails.length` is `3`, which correctly matches the LIS length (`[2, 3, 4]`). Replacing `2` with `1` only prepares `tails` for any future numbers smaller than 2 without corrupting the length counter.

##### How to Reconstruct the Actual LIS in `O(n log n)`:
To output the actual sequence in `O(n log n)`:
Store the array index of each card in each pile, and maintain a `parent[i]` array storing which array index sat atop `pile[k - 1]` when `nums[i]` was placed on `pile[k]`. Backtrack from the top of the last pile to print the exact LIS!

---

#### 6. The 60-Second Senior/Staff Interview Verbal Pitch

When asked: *"How did you arrive at the O(n log n) solution and why does it work?"*

> *"In the O(n^2) DP, `dp[i]` finds the longest subsequence ending at `i` by scanning all previous elements. To optimize this backward search from `O(n)` to `O(log n)`, I inverted the state: instead of finding the length given an index, I tracked `tails[len]`, which stores the minimum tail value among all subsequences of length `len` found so far.*
>
> *Because a smaller tail is strictly more advantageous for extending future elements, this greedy choice is optimal. Furthermore, `tails` is strictly monotonic: a sequence of length `k + 1` must end with a larger value than a sequence of length `k`. This allows me to use Binary Search to find where each incoming number fits in `O(log n)` time.*
>
> *This maps directly to Patience Sorting: each pile top corresponds to an element in `tails`. Because elements within the same pile are non-increasing, any strictly increasing subsequence can take at most one card from each pile (by Pigeonhole Principle). Meanwhile, back-pointers across piles guarantee we can always reconstruct an increasing subsequence of length equal to the number of piles. Therefore, the number of piles is strictly equal to the LIS length."*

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
