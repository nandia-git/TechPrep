# Problem 01: Longest Common Subsequence (LCS)

* **LeetCode Number:** 1143
* **LeetCode Link:** [Longest Common Subsequence - LeetCode](https://leetcode.com/problems/longest-common-subsequence/)
* **Difficulty:** Medium
* **Pattern:** DP on Strings (2-Sequence Alignment / Foundational String DP)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `text1` and `text2`, return the **length of their longest common subsequence**. If there is no common subsequence, return `0`.

A **subsequence** of a string is a new string generated from the original string with some characters (can be none) deleted without changing the relative order of the remaining characters.
* E.g., `"ace"` is a subsequence of `"abcde"`.

A **common subsequence** of two strings is a subsequence that is common to both strings.

### Example 1:
```text
Input: text1 = "abcde", text2 = "ace"
Output: 3
Explanation: The longest common subsequence is "ace" and its length is 3.
```

### Example 2:
```text
Input: text1 = "abc", text2 = "abc"
Output: 3
Explanation: The longest common subsequence is "abc" and its length is 3.
```

### Example 3:
```text
Input: text1 = "abc", text2 = "def"
Output: 0
Explanation: There is no such common subsequence, so the result is 0.
```

### Constraints:
* `1 <= text1.length, text2.length <= 1000`
* `text1` and `text2` consist of only lowercase English characters.

---

## 2. Paradigm Shift: From "Pick / Not-Pick" to "Match / Not-Match"

In earlier patterns (Knapsack, Subsets, House Robber, Stocks), your fundamental mental model on a single sequence was:
* **PICK vs. NOT-PICK:**
  * In Knapsack: Do I take this item into the bag or leave it?
  * In Subsets: Do I include this number in the current subset or exclude it?
  * In Stocks: Do I execute a trade today or stay idle?
  * Only **one index pointer** (`i`) was advancing through a single sequence.

In **2-Sequence DP (DP on Strings)**, we are aligning **two sequences simultaneously** with two pointers `(i, j)`:
* The decision paradigm evolves from single-element **Pick / Not-Pick** to paired **MATCH / NOT-MATCH**:

| Decision Scenario | Condition | Physical Action | Recurrence Transition | Connection to Pick / Not-Pick |
|---|---|---|---|---|
| **MATCH** | `text1[i] == text2[j]` | Greedily consume both characters | `1 + f(i - 1, j - 1)` | **PICK BOTH:** We pick this matching pair into our common subsequence and advance both pointers. |
| **NOT-MATCH (Branch A)** | `text1[i] != text2[j]` | Discard `text1[i]`, keep `text2[j]` active | `f(i - 1, j)` | **NOT-PICK `text1[i]`:** Discard `text1[i]` because maybe `text2[j]` can match an earlier character in `text1`. |
| **NOT-MATCH (Branch B)** | `text1[i] != text2[j]` | Discard `text2[j]`, keep `text1[i]` active | `f(i, j - 1)` | **NOT-PICK `text2[j]`:** Discard `text2[j]` because maybe `text1[i]` can match an earlier character in `text2`. |

When characters do **NOT MATCH**, we cannot pick both. Since we do not know in advance which discarded character yields the longer future common subsequence, we branch on both "Not-Pick" possibilities and take the maximum:
```text
if (text1[i] != text2[j]) {
    return max(
        f(i - 1, j),  // NOT-PICK text1[i] (search text1[0..i-1] against text2[0..j])
        f(i, j - 1)   // NOT-PICK text2[j] (search text1[0..i] against text2[0..j-1])
    );
}
```

---

## 3. The 2-Pointer Decision Tree

Let `i` be the index pointer in `text1` and `j` be the index pointer in `text2`.

When comparing `text1[i]` and `text2[j]`, there are fundamentally **only two cases**:

```text
                                f(i, j)
                               /       \
       if text1[i] == text2[j]           if text1[i] != text2[j]
              (MATCH!)                         (NOT-MATCH!)
                 |                                  |
       1 + f(i - 1, j - 1)                max(f(i - 1, j), f(i, j - 1))
   (Consume both characters)           (Not-pick text1[i] OR not-pick text2[j])
```

### 1. The Match Case (`text1[i] == text2[j]`):
Both characters are identical. Greedily matching these two characters is provably optimal:
* Contribute `1` to the LCS length.
* Advance both pointers simultaneously: `1 + f(i - 1, j - 1)`.

### 2. The Not-Match Case (`text1[i] != text2[j]`):
The characters differ, so they cannot be paired together. We explore both single "Not-Pick" choices:
* **Option A (Not-Pick `text1[i]`):** Advance `i` backward: `f(i - 1, j)`.
* **Option B (Not-Pick `text2[j]`):** Advance `j` backward: `f(i, j - 1)`.
* Take the best outcome: `max(f(i - 1, j), f(i, j - 1))`.

*(Note: Why don't we consider `f(i - 1, j - 1)` on mismatch? Because discarding both characters at once is strictly a subproblem already covered by discarding just one of them; it can never produce a larger answer).*

---

## 3. The 1-Based Coordinate Shifting Invariant

In pure recursion, we index from `0` to `m - 1` and `0` to `n - 1`, with base cases when `index < 0`.

In bottom-up tabulation, negative index checks (`dp[-1][j]`) are not allowed in array lookups.
We shift all indices by `+1`:
* `dp[i][j]` represents the LCS of prefixes `text1[0 .. i - 1]` and `text2[0 .. j - 1]`.
* Row `0` represents an **empty `text1`** (`""`).
* Col `0` represents an **empty `text2`** (`""`).
* Any string compared with an empty string has LCS `0`:
  * `dp[0][j] = 0` for all `j`
  * `dp[i][0] = 0` for all `i`

This coordinate shift makes array lookups clean, elegant, and completely branchless!

---

# PART 1: The Canonical DP Progression

---

### Step 1.1: Pure Recursion (0-Based)

```java
public int longestCommonSubsequenceRec(String text1, String text2) {
    return lcsHelperRec(text1.length() - 1, text2.length() - 1, text1, text2);
}

private int lcsHelperRec(int i, int j, String s1, String s2) {
    // Base Case: either string is exhausted
    if (i < 0 || j < 0) {
        return 0;
    }

    if (s1.charAt(i) == s2.charAt(j)) {
        return 1 + lcsHelperRec(i - 1, j - 1, s1, s2);
    }

    return Math.max(
        lcsHelperRec(i - 1, j, s1, s2),
        lcsHelperRec(i, j - 1, s1, s2)
    );
}
```

* **Time Complexity:** `O(2^(m + n))` exponential due to binary branching at each step.
* **Space Complexity:** `O(m + n)` maximum recursion depth.

---

### Step 1.2: Top-Down Memoization (`dp[m][n]`)

We cache the results of `(i, j)` in a 2D table of size `m x n`:

```java
public int longestCommonSubsequenceMemo(String text1, String text2) {
    int m = text1.length();
    int n = text2.length();
    int[][] dp = new int[m][n];
    for (int[] row : dp) {
        Arrays.fill(row, -1);
    }
    return lcsHelperMemo(m - 1, n - 1, text1, text2, dp);
}

private int lcsHelperMemo(int i, int j, String s1, String s2, int[][] dp) {
    if (i < 0 || j < 0) {
        return 0;
    }

    if (dp[i][j] != -1) {
        return dp[i][j];
    }

    if (s1.charAt(i) == s2.charAt(j)) {
        return dp[i][j] = 1 + lcsHelperMemo(i - 1, j - 1, s1, s2, dp);
    }

    return dp[i][j] = Math.max(
        lcsHelperMemo(i - 1, j, s1, s2, dp),
        lcsHelperMemo(i, j - 1, s1, s2, dp)
    );
}
```

* **Time Complexity:** `O(m * n)` because there are `m * n` distinct states.
* **Space Complexity:** `O(m * n)` table + `O(m + n)` recursion stack.

---

### Step 1.3: Bottom-Up Tabulation (`dp[m + 1][n + 1]`)

Convert from top-down to bottom-up using the 1-based coordinate shift:

```java
public int longestCommonSubsequenceTabulation(String text1, String text2) {
    int m = text1.length();
    int n = text2.length();

    int[][] dp = new int[m + 1][n + 1];

    // Base cases: dp[0][j] = 0 and dp[i][0] = 0 (implicitly 0 in Java)

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[i][j] = 1 + dp[i - 1][j - 1];
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
    }

    return dp[m][n];
}
```

* **Time Complexity:** `O(m * n)`.
* **Space Complexity:** `O(m * n)`.

---

### Step 1.4: Space Optimization with Two 1D Arrays (`prev` & `curr`)

Notice the dependencies of cell `dp[i][j]`:
* `dp[i - 1][j - 1]` (previous row, previous col)
* `dp[i - 1][j]` (previous row, same col)
* `dp[i][j - 1]` (current row, previous col)

Row `i` **only depends on row `i - 1`**! We can replace the 2D matrix with two 1D arrays of size `n + 1`:

```java
public int longestCommonSubsequenceTwoRows(String text1, String text2) {
    int m = text1.length();
    int n = text2.length();

    int[] prev = new int[n + 1];
    int[] curr = new int[n + 1];

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                curr[j] = 1 + prev[j - 1];
            } else {
                curr[j] = Math.max(prev[j], curr[j - 1]);
            }
        }
        System.arraycopy(curr, 0, prev, 0, n + 1);
    }

    return prev[n];
}
```

* **Time Complexity:** `O(m * n)`.
* **Space Complexity:** `O(n)` auxiliary space.

---

### Step 1.5: Ultra Space Optimization: Single 1D Array (`O(min(m, n))`)

We can compress the space to a **single 1D array** and guarantee `O(min(m, n))` space by:
1. Ensuring `text2` is the shorter string (`if (m < n) swap(text1, text2)`).
2. Maintaining `prevDiagonal` in a scalar variable to remember `dp[i - 1][j - 1]` before it gets overwritten!

```java
public int longestCommonSubsequenceSingleRow(String text1, String text2) {
    // Ensure text2 is always the shorter string for minimum memory:
    if (text1.length() < text2.length()) {
        return longestCommonSubsequenceSingleRow(text2, text1);
    }

    int m = text1.length();
    int n = text2.length();

    int[] dp = new int[n + 1];

    for (int i = 1; i <= m; i++) {
        int prevDiagonal = 0; // Represents dp[i - 1][j - 1]
        for (int j = 1; j <= n; j++) {
            int temp = dp[j]; // Save dp[i - 1][j] before overwriting
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[j] = 1 + prevDiagonal;
            } else {
                dp[j] = Math.max(dp[j], dp[j - 1]);
            }
            prevDiagonal = temp;
        }
    }

    return dp[n];
}
```

* **Time Complexity:** `O(m * n)`.
* **Space Complexity:** `O(min(m, n))` single 1D array!

---

# PART 2: Reconstructing the Actual LCS String

A classic interview follow-up to LeetCode 1143 is:
> *"You gave me the length of the LCS. Now write a function to return the actual common subsequence string!"*

### The Path Reconstruction Algorithm:
Start from `(m, n)` in the full tabulation table and trace backward:
1. If `text1[i - 1] == text2[j - 1]`:
   * This character was part of the LCS!
   * Append `text1[i - 1]` to result, and move diagonally to `(i - 1, j - 1)`.
2. If `text1[i - 1] != text2[j - 1]`:
   * Move in the direction of the larger neighbor:
   * If `dp[i - 1][j] > dp[i][j - 1]`, move **up** `(i - 1, j)`.
   * Else, move **left** `(i, j - 1)`.
3. Reverse the collected string!

```java
public String reconstructLCS(String text1, String text2) {
    int m = text1.length();
    int n = text2.length();
    int[][] dp = new int[m + 1][n + 1];

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[i][j] = 1 + dp[i - 1][j - 1];
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
    }

    StringBuilder sb = new StringBuilder();
    int i = m, j = n;
    while (i > 0 && j > 0) {
        if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
            sb.append(text1.charAt(i - 1));
            i--;
            j--;
        } else if (dp[i - 1][j] > dp[i][j - 1]) {
            i--; // Move up
        } else {
            j--; // Move left
        }
    }

    return sb.reverse().toString();
}
```

* **Reconstruction Time:** `O(m + n)` linear time walk from `(m, n)` to `(0, 0)`.

---

# PART 3: The Master Blueprint for String DP

LCS is not just one problem; it is the **parent pattern** of an entire class of interview problems:

| Problem | Mathematical Reduction to LCS | Time Complexity |
|---|---|---|
| **1. Print LCS** | Backtrack through `dp[m + 1][n + 1]` table | `O(m * n)` |
| **2. Longest Palindromic Subsequence (LC 516)** | `LCS(s, reverse(s))` | `O(n^2)` |
| **3. Min Insertions to make Palindrome (LC 1312)** | `n - LPS(s) = n - LCS(s, reverse(s))` | `O(n^2)` |
| **4. Delete Operation for Two Strings (LC 583)** | `m + n - 2 * LCS(s1, s2)` | `O(m * n)` |
| **5. Shortest Common Supersequence (LC 1092)** | `m + n - LCS(s1, s2)` | `O(m * n)` |

---

# PART 4: Comprehensive Comparison Table

| Formulation | Method | State Representation | Auxiliary Space | Time Complexity | Best Interview Use |
|---|---|---|---|---|---|
| **1. Pure Recursion** | Top-down | `f(i, j)` | `O(m + n)` stack | `O(2^(m+n))` | Explaining the decision tree |
| **2. Memoization** | Top-down | `dp[m][n]` | `O(m * n)` + stack | `O(m * n)` | Fast, intuitive derivation |
| **3. Tabulation** | Bottom-up | `dp[m + 1][n + 1]` | `O(m * n)` table | `O(m * n)` | Mandatory when reconstructing string |
| **4. Two 1D Rows** | Bottom-up | `prev, curr` | `O(n)` | `O(m * n)` | ⭐ **User Solution** (Clean rolling arrays) |
| **5. Single 1D Row** | Bottom-up | `dp[min(m, n)]` | `O(min(m, n))` | `O(m * n)` | ⭐ **Optimal production implementation** |
