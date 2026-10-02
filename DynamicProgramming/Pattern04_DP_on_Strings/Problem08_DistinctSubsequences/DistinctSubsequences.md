# Problem 08: Distinct Subsequences

* **Problem Links:** [LeetCode 115 - Distinct Subsequences](https://leetcode.com/problems/distinct-subsequences/)
* **Difficulty:** Hard
* **Pattern:** DP on Strings (2-Sequence Alignment & Combinatorial Subsequence Counting)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `s` and `t`, return the **number of distinct subsequences** of `s` which equals `t`.

A string's **subsequence** is a new string formed from the original string by deleting some (can be none) of the characters without disturbing the relative positions of the remaining characters (e.g., `"ACE"` is a subsequence of `"ABCDE"` while `"AEC"` is not).

The test cases are generated so that the answer fits on a **32-bit signed integer**.

### Example 1:
```text
Input: s = "rabbbit", t = "rabbit"
Output: 3
Explanation:
As shown below, there are 3 ways you can generate "rabbit" from s:
1. rabb_bit  (skip 'b' at index 4)
2. rab_bbit  (skip 'b' at index 3)
3. ra_bbbit  (skip 'b' at index 2)
```

### Example 2:
```text
Input: s = "babgbag", t = "bag"
Output: 5
Explanation:
There are 5 ways you can generate "bag" from s:
1. ba_b_bag  (b at 0, a at 1, g at 4)
2. ba___bag  (b at 0, a at 1, g at 6)
3. b_a__bag  (b at 0, a at 3, g at 6)
4. __ab_bag  (b at 2, a at 3, g at 6)
5. ___b_bag  (b at 4, a at 5, g at 6)
```

### Constraints:
* `1 <= s.length, t.length <= 1000`
* `s` and `t` consist of English letters.

---

## 2. Core Mental Model: Combinatorial Subsequence Partitioning

### Why is this Problem Different from LCS?
* In **Longest Common Subsequence (LCS)**, our goal is **optimization** (`max` / `min`). We seek the longest length or shortest supersequence.
* In **Distinct Subsequences**, our goal is **counting** the total number of valid matching index paths.
* In combinatorics, when counting the number of ways to achieve an outcome, we partition the universe of valid possibilities into **mutually exclusive (disjoint) subsets** and sum their sizes:

```text
+-------------------------------------------------------------------------------+
|                       THE ADDITION PRINCIPLE (RULE OF SUM)                    |
+-------------------------------------------------------------------------------+
|                                                                               |
|   Suppose an event E can occur either through Option A or Option B, and       |
|   Option A and Option B CANNOT occur simultaneously (they are disjoint):      |
|                                                                               |
|                           Ways(E) = Ways(A) + Ways(B)                         |
|                                                                               |
+-------------------------------------------------------------------------------+
```

### The State Formulation
Let `dp[i][j]` denote the number of distinct subsequences of prefix `s[0...i-1]` that equal prefix `t[0...j-1]`.

When examining character `s[i-1]` against `t[j-1]`:

```text
                                s[i-1] vs t[j-1]
                                       |
                 +---------------------+---------------------+
                 |                                           |
           s[i-1] == t[j-1]                            s[i-1] != t[j-1]
                 |                                           |
         +-------+-------+                                   |
         |               |                                   |
     Choice 1:       Choice 2:                           Choice 1:
   USE s[i-1]      SKIP s[i-1]                         Must SKIP s[i-1]
   to match        and look for                        (No match possible)
   t[j-1]          t[j-1] in s[0...i-2]                      |
         |               |                                   |
  dp[i-1][j-1]   +   dp[i-1][j]                         dp[i-1][j]
```

### 1. Match Case (`s[i-1] == t[j-1]`):
* **Option A (Match / Pick):** We pair `s[i-1]` with `t[j-1]`. The remaining task is to match prefix `s[0...i-2]` with prefix `t[0...j-2]`. There are `dp[i-1][j-1]` ways to do this.
* **Option B (Skip / Don't Pick):** Even though `s[i-1]` matches `t[j-1]`, we choose **not** to consume this occurrence. We leave `t[0...j-1]` intact and look for other matches earlier in `s[0...i-2]`. There are `dp[i-1][j]` ways to do this.
* **Total Ways:** Because Option A uses character index `i-1` of `s` and Option B never uses index `i-1` of `s`, these two sets of subsequences are **guaranteed to be disjoint**. Hence:
  ```text
  dp[i][j] = dp[i-1][j-1] + dp[i-1][j]
  ```

### 2. Mismatch Case (`s[i-1] != t[j-1]`):
* Since `s[i-1]` does not match `t[j-1]`, it is impossible to use `s[i-1]` to complete `t[0...j-1]`.
* We have only **one** valid move: ignore `s[i-1]` and search for `t[0...j-1]` in prefix `s[0...i-2]`.
  ```text
  dp[i][j] = dp[i-1][j]
  ```

### 3. Base Case Invariants
* **`dp[i][0] = 1` for all `0 <= i <= m`:**
  An empty target string `t = ""` has exactly **1 subsequence** in any prefix of `s`—the empty subsequence (formed by deleting all characters).
* **`dp[0][j] = 0` for all `1 <= j <= n`:**
  A non-empty target string `t` can **never** be formed from an empty source string `s = ""`.
* **`dp[0][0] = 1`:**
  An empty source matches an empty target in exactly 1 way.

---

## 3. Visual Execution Trace: `s = "rabbbit"`, `t = "rabbit"`

Let `m = 7` (`"rabbbit"`), `n = 6` (`"rabbit"`).

```text
       Ø    r    a    b    b    i    t
  Ø:   1    0    0    0    0    0    0
  r:   1    1    0    0    0    0    0
  a:   1    1    1    0    0    0    0
  b:   1    1    1    1    0    0    0
  b:   1    1    1    2    1    0    0
  b:   1    1    1    3    3    0    0
  i:   1    1    1    3    3    3    0
  t:   1    1    1    3    3    3    3

Final Answer: dp[7][6] = 3
```

### Trace of the 3 'b' characters in `s`:
1. **First 'b' (`i = 3`):**
   - Matches `t[2] = 'b'`: `dp[3][3] = dp[2][2] + dp[2][3] = 1 + 0 = 1`.
2. **Second 'b' (`i = 4`):**
   - Matches `t[2] = 'b'`: `dp[4][3] = dp[3][2] + dp[3][3] = 1 + 1 = 2`.
   - Matches `t[3] = 'b'`: `dp[4][4] = dp[3][3] + dp[3][4] = 1 + 0 = 1`.
3. **Third 'b' (`i = 5`):**
   - Matches `t[2] = 'b'`: `dp[5][3] = dp[4][2] + dp[4][3] = 1 + 2 = 3`.
   - Matches `t[3] = 'b'`: `dp[5][4] = dp[4][3] + dp[4][4] = 2 + 1 = 3`.

Notice how Pascal's triangle-like combinations `(3 choose 2 = 3)` naturally emerge from the recurrence!

---

## 4. Deep Walkthrough of User's Solution & Optimization Progression

The user provided four progressive implementations:

```text
+-----------------------+-----------------------+-----------------------+-----------------------+
| 1. Pure Recursion     | 2. Memoization        | 3. 2D Tabulation      | 4. 2-Row Space Opt    |
| Time: O(2^m)          | Time: O(m * n)        | Time: O(m * n)        | Time: O(m * n)        |
| Space: O(m) stack     | Space: O(mn) + O(m)   | Space: O(m * n)       | Space: O(n)           |
+-----------------------+-----------------------+-----------------------+-----------------------+
```

### The Missing Step: 1D Single Array Ultra-Optimization
In the 2-row formulation:
```java
curr[j] = prev[j-1] + prev[j]; // if match
curr[j] = prev[j];             // if mismatch
```
Notice two vital properties:
1. `curr[j]` depends only on `prev[j-1]` (left in previous row) and `prev[j]` (same column in previous row).
2. If `s[i-1] != t[j-1]`, `curr[j] = prev[j]`. That is, the value **does not change at all** from the previous row!

### The Reverse Traversal Invariant
If we collapse `prev` and `curr` into a **single 1D array** `dp` of size `n + 1`:
```java
int[] dp = new int[n + 1];
dp[0] = 1;

for (int i = 1; i <= m; i++) {
    for (int j = n; j >= 1; j--) {  // REVERSE TRAVERSAL!
        if (s.charAt(i - 1) == t.charAt(j - 1)) {
            dp[j] = dp[j] + dp[j - 1];
        }
        // If characters mismatch, dp[j] stays dp[j], so DO NOTHING!
    }
}
```

```text
Why Reverse Traversal is Mandatory:

Forward Traversal (j = 1 -> n) [WRONG]:
  When computing dp[j], dp[j-1] was ALREADY overwritten by the CURRENT row i!
  This creates a feedback loop where character s[i-1] is reused multiple times!

Reverse Traversal (j = n -> 1) [CORRECT]:
  When computing dp[j], dp[j-1] has NOT been overwritten yet.
  It still contains the exact value from the PREVIOUS row i-1!
```

---

## 5. Subtle Pitfalls & Edge Cases

### 1. Early Pruning When `s.length() < t.length()`
A subsequence of `s` cannot have length greater than `s`. If `m < n`, it is mathematically impossible for `s` to contain `t`. We can immediately return `0` in `O(1)` time.

### 2. Empty Strings
* If `t = ""` (empty target): Result is `1` (empty subsequence matches).
* If `s = ""` and `t != ""`: Result is `0`.
* If `s = ""` and `t = ""`: Result is `1`.

### 3. All Characters Identical (`s = "aaaaa", t = "aa"`)
This reduces directly to the binomial coefficient:
```text
C(m, n) = m! / (n! * (m - n)!)
For m = 5, n = 2: C(5, 2) = 10 ways.
```

### 4. Integer Overflow in General Scenarios
* LeetCode guarantees the answer fits within a 32-bit signed integer for valid inputs.
* However, in intermediate DP cells or competitive programming, the sum `dp[i-1][j-1] + dp[i-1][j]` could exceed `Integer.MAX_VALUE` if inputs were larger or unconstrained. In such cases, 64-bit `long`, `BigInteger`, or modulo arithmetic (`% 10^9 + 7`) must be employed.

---

## 6. Complete Implementations Side-by-Side

### Strategy 1: Top-Down DP with Memoization
```java
class Solution {
    public int numDistinct(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) return 0;
        int m = s.length(), n = t.length();
        int[][] memo = new int[m][n];
        for (int[] row : memo) Arrays.fill(row, -1);
        return solve(m - 1, n - 1, s, t, memo);
    }

    private int solve(int i, int j, String s, String t, int[][] memo) {
        if (j < 0) return 1; // All characters of t matched
        if (i < 0) return 0; // Exhausted s with characters of t remaining
        if (memo[i][j] != -1) return memo[i][j];

        if (s.charAt(i) == t.charAt(j)) {
            memo[i][j] = solve(i - 1, j - 1, s, t, memo) + solve(i - 1, j, s, t, memo);
        } else {
            memo[i][j] = solve(i - 1, j, s, t, memo);
        }
        return memo[i][j];
    }
}
```
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n)` table + `O(m)` recursion stack.

---

### Strategy 2: Bottom-Up 2D Tabulation
```java
class Solution {
    public int numDistinct(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) return 0;
        int m = s.length(), n = t.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) dp[i][0] = 1;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + dp[i - 1][j];
                } else {
                    dp[i][j] = dp[i - 1][j];
                }
            }
        }
        return dp[m][n];
    }
}
```
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n)`

---

### Strategy 3: 1D Single Array Space Optimization (Globally Optimal)
```java
class Solution {
    public int numDistinct(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) return 0;
        int m = s.length(), n = t.length();
        int[] dp = new int[n + 1];
        dp[0] = 1;

        for (int i = 1; i <= m; i++) {
            char sc = s.charAt(i - 1);
            for (int j = n; j >= 1; j--) {
                if (sc == t.charAt(j - 1)) {
                    dp[j] = dp[j] + dp[j - 1];
                }
            }
        }
        return dp[n];
    }
}
```
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(n)`

---

### Strategy 4: Sparse Occurrence-Map Optimization
When the alphabet is large or matches are sparse, precomputing positions of each character in `t` allows us to skip all inner-loop iterations where characters mismatch:
```java
class Solution {
    public int numDistinct(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) return 0;
        int m = s.length(), n = t.length();

        @SuppressWarnings("unchecked")
        List<Integer>[] pos = new ArrayList[256];
        for (int j = n; j >= 1; j--) {
            char c = t.charAt(j - 1);
            if (pos[c] == null) pos[c] = new ArrayList<>();
            pos[c].add(j); // Decreasing order
        }

        int[] dp = new int[n + 1];
        dp[0] = 1;

        for (int i = 0; i < m; i++) {
            char c = s.charAt(i);
            if (c < 256 && pos[c] != null) {
                for (int j : pos[c]) {
                    dp[j] += dp[j - 1];
                }
            }
        }
        return dp[n];
    }
}
```
* **Time Complexity:** `O(m * k)` where `k <= n` is the frequency of character `c` in `t`.
* **Space Complexity:** `O(n + |Sigma|)`

---

## 7. Comparison Table

| Approach | Time Complexity | Space Complexity | Stack Depth | Cache Locality | Interview Suitability |
|---|---|---|---|---|---|
| **Brute Force Recursion** | `O(2^m)` | `O(m)` | `O(m)` | Poor | Baseline explanation only |
| **Top-Down Memoization** | `O(m * n)` | `O(m * n) + O(m)` | `O(m)` | Moderate | Good for initial derivation |
| **Bottom-Up 2D Tabulation** | `O(m * n)` | `O(m * n)` | `O(1)` | Good (row-major) | Standard expected solution |
| **2-Row Space Optimized** | `O(m * n)` | `O(n)` | `O(1)` | Very Good | Excellent follow-up |
| **1D Single Array DP** | `O(m * n)` | `O(n)` | `O(1)` | Optimal | **Globally Optimal Interview Code** |
| **Sparse Occurrence DP** | `O(m * k)` | `O(n + \|Sigma\|)` | `O(1)` | High | Staff / SDE-3 Bar Raiser Edge |

---

## 8. SDE-3 Interview Follow-Up Questions

### Follow-Up 1: What if `s` is streamed from an infinite network socket?
* **Answer:** With our **1D Single Array DP**, we maintain an array of size `n + 1` in memory. Each incoming character `sc` from the network stream can update the 1D array in `O(n)` time using reverse traversal. Space remains strictly `O(n)` regardless of the length of the stream!

### Follow-Up 2: What if we also need to return the actual subsequences (or index sets)?
* **Answer:** Maintain a backpointer graph or parent pointers during 2D DP. Trace from `(m, n)` backwards:
  * When `s[i-1] == t[j-1]`, branch into both `(i-1, j-1)` (using `i-1`) and `(i-1, j)` (skipping `i-1`).
  * Note that since the number of distinct subsequences can be exponential in output size, generating the actual strings takes `O(Ans * n)` time.

### Follow-Up 3: What if the counts can exceed 64-bit integer limits?
* **Answer:** Use `java.math.BigInteger` or represent numbers via modular hashing / prime rings if only identity or verification is required.
