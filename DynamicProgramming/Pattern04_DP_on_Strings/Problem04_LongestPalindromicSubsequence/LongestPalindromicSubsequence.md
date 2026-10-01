# Problem 04: Longest Palindromic Subsequence

* **Problem Links:** [LeetCode 516 - Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/)
* **Difficulty:** Medium
* **Pattern:** DP on Strings (LCS Reduction & Interval DP)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given a string `s`, find the **longest palindromic subsequence's length** in `s`.

A **subsequence** is a sequence that can be derived from another sequence by deleting some or no elements without changing the order of the remaining elements.

A string is **palindromic** if it reads the same forward and backward.

### Example 1:
```text
Input: s = "bbbab"
Output: 4
Explanation: One possible longest palindromic subsequence is "bbbb".
             Another is "bbab" reversed? No, "bbab" is not palindromic. "bbbb" is.
```

### Example 2:
```text
Input: s = "cbbd"
Output: 2
Explanation: One possible longest palindromic subsequence is "bb".
```

### Example 3:
```text
Input: s = "agbcba"
Output: 5
Explanation: The longest palindromic subsequence is "abcba" of length 5 (skipping 'g').
```

### Constraints:
* `1 <= s.length <= 1000`
* `s` consists only of lowercase English letters.

---

## 2. Core Mental Model: Dual Perspectives

There are **two distinct mental models** to solve this problem. Understanding both is essential for senior technical interviews:

```text
+-------------------------------------------------------------------------------+
|                       TWO WAYS TO VIEW PALINDROMIC SUBSEQUENCE                |
+-----------------------------------+-------------------------------------------+
| Perspective 1: LCS Reduction      | Perspective 2: Direct Interval DP         |
+-----------------------------------+-------------------------------------------+
| Mental Model:                     | Mental Model:                             |
| A palindrome is identical to its  | Expand/shrink from ends [i ... j]         |
| reverse. Therefore:               | Two pointers moving inward on s itself    |
| LPS(s) = LCS(s, reverse(s))       | dp[i][j] = LPS in substring s[i..j]       |
+-----------------------------------+-------------------------------------------+
| Recurrence:                       | Recurrence:                               |
| s[i-1] == rev[j-1]:               | s[i] == s[j]:                             |
|   1 + dp[i-1][j-1]                |   2 + dp[i+1][j-1] (or 1 if i == j)       |
| s[i-1] != rev[j-1]:               | s[i] != s[j]:                             |
|   max(dp[i-1][j], dp[i][j-1])     |   max(dp[i+1][j], dp[i][j-1])             |
+-----------------------------------+-------------------------------------------+
| Setup:                            | Setup:                                    |
| Allocate rev = reverse(s)         | No extra string allocation                |
| Uses existing LCS machinery       | Teaches Interval DP traversal order       |
+-----------------------------------+-------------------------------------------+
```

### Why Does `LPS(s) = LCS(s, reverse(s))` Work?

1. **Definition of Palindrome:** A string `P` is a palindrome if and only if `P == reverse(P)`.
2. **Subsequence Preservation:** If `P` is a subsequence of `s`, then `reverse(P)` is a subsequence of `reverse(s)`.
3. **Common Subsequence:** Since `P == reverse(P)`, `P` must simultaneously be a subsequence of `s` and a subsequence of `reverse(s)`.
4. **Maximality:** The longest such subsequence common to both is by definition the Longest Common Subsequence of `s` and `reverse(s)`.

---

## 3. Deep Walkthrough of User's 4 Solutions

The user provided the complete 4-stage DP progression using the LCS Reduction:

### Stage 1: Pure Recursion
```text
State: lcsHelper(index1, index2, s, rev)
Base Case: if index1 < 0 or index2 < 0 => 0
Transitions:
  if s[index1] == rev[index2]:
      1 + lcsHelper(index1 - 1, index2 - 1, s, rev)
  else:
      max(lcsHelper(index1 - 1, index2, s, rev), lcsHelper(index1, index2 - 1, s, rev))
Time Complexity:  O(2^(m+n)) = O(2^(2n))
Space Complexity: O(n) call stack
```

### Stage 2: Top-Down Memoization
```text
Table: dp[n][n] initialized to -1
Prevents recomputing the same (index1, index2) subproblem across overlapping branches.
Time Complexity:  O(n^2)
Space Complexity: O(n^2) table + O(n) call stack
```

### Stage 3: Bottom-Up Tabulation (1-Based Indexing)
```text
Table: dp[n+1][n+1]
dp[0][j] = 0, dp[i][0] = 0 (empty string matches nothing)
Iterate: i from 1 to n, j from 1 to n
Time Complexity:  O(n^2)
Space Complexity: O(n^2)
```

### Stage 4: Space-Optimized DP (Two 1D Rows)
```text
Row i only looks at row i-1 (prev) and current row (curr).
prev[j]: dp[i-1][j]
curr[j-1]: dp[i][j-1]
prev[j-1]: dp[i-1][j-1]
Time Complexity:  O(n^2)
Space Complexity: O(n)
```

---

## 4. Alternative: Direct Interval DP (Without String Reversal)

In an interview, an interviewer might ask:
> *"Can you solve this without creating a reversed copy of the string?"*

This leads directly to **Interval DP**:

```text
Let dp[i][j] = length of LPS in substring s[i ... j] (0 <= i <= j < n).

Base Cases:
  dp[i][i] = 1 (single character is always a palindrome of length 1)
  dp[i][j] = 0 for i > j (empty substring)

Transitions:
  If s[i] == s[j]:
      dp[i][j] = 2 + dp[i + 1][j - 1]   (both ends contribute 2 characters)
  If s[i] != s[j]:
      dp[i][j] = max(dp[i + 1][j], dp[i][j - 1]) (skip left char OR skip right char)
```

### Traversal Order for Interval DP:
Notice `dp[i][j]` depends on:
* `dp[i + 1][j - 1]` (row `i + 1`, col `j - 1` -> Down-Left)
* `dp[i + 1][j]`     (row `i + 1`, col `j`     -> Down)
* `dp[i][j - 1]`     (row `i`,     col `j - 1` -> Left)

Therefore, we must fill rows from bottom to top (`i` from `n - 1` down to `0`), and cols from left to right (`j` from `i + 1` to `n - 1`):

```java
int n = s.length();
int[][] dp = new int[n][n];

for (int i = 0; i < n; i++) {
    dp[i][i] = 1; // Length 1 base case
}

for (int i = n - 1; i >= 0; i--) {
    for (int j = i + 1; j < n; j++) {
        if (s.charAt(i) == s.charAt(j)) {
            dp[i][j] = 2 + dp[i + 1][j - 1];
        } else {
            dp[i][j] = Math.max(dp[i + 1][j], dp[i][j - 1]);
        }
    }
}
return dp[0][n - 1];
```

---

## 5. Reconstructing the Actual Palindrome String

To print the actual longest palindromic string:
1. Use two pointers `i = 0, j = n - 1` on the `dp[n][n]` interval table.
2. If `s.charAt(i) == s.charAt(j)`:
   - Append to left and right buffers (or single buffer and wrap).
   - Move `i++`, `j--`.
3. Else:
   - If `dp[i + 1][j] > dp[i][j - 1]`: move `i++` (skip left).
   - Else: move `j--` (skip right).
4. If `i == j`, add the center character.

---

## 6. Downstream Problems & Follow-Ups

Mastering LPS immediately unlocks solutions to three other classical problems:

```text
+-------------------------------------------------------------+-----------------------+
| Downstream Problem                                          | Formula               |
+-------------------------------------------------------------+-----------------------+
| LC 1312: Min Insertions to make string palindrome           | n - LPS(s)            |
| GFG:     Min Deletions to make string palindrome            | n - LPS(s)            |
| LC 132:  Palindrome Partitioning II (cut boundaries)       | Uses palindrome table |
+-------------------------------------------------------------+-----------------------+
```

### Why is Min Insertions = `n - LPS(s)`?
* Find the characters that ALREADY form the longest palindromic skeleton (`LPS(s)` characters).
* The remaining `n - LPS(s)` characters are the "unpaired" ones.
* To make the whole string a palindrome with minimal insertions, we only need to insert a matching twin for each of the `n - LPS(s)` unpaired characters!

---

## 7. Complexity & Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | When to use in interviews |
|---|---|---|---|---|---|
| **Brute Force (Subsets)** | `O(2^n * n)` | `O(n)` | Conceptually trivial | Exponential TLE for `n > 20` | Never, except to explain why DP is required |
| **LCS Reduction (User's Sol 4)** | `O(n^2)` | `O(n)` | Reuses existing LCS code verbatim | Allocates `reverse(s)` string | Standard recommended approach |
| **Direct Interval DP** | `O(n^2)` | `O(n^2)` | No extra string allocation; intuitive range shrinking | Requires careful nested loop bounds (`i` down to 0) | High interview praise for deep DP understanding |
| **Interval DP (1D Space)** | `O(n^2)` | `O(n)` | Best memory profile on single string | Requires temporary variable for `dp[i+1][j-1]` | Optimal follow-up |

---

## 8. Subtle Pitfalls & Edge Cases

1. **Single Character String:** `s = "a"`. Return `1`.
2. **All Same Characters:** `s = "aaaa"`. Returns `4` (`len(s)`).
3. **No Characters Repeat:** `s = "abcdef"`. Any single character is a palindrome. Output must be `1`, NOT `0`.
4. **Even-length Palindrome Base Case in Interval DP:**
   When `j = i + 1` (length 2 substring, e.g., `"bb"`), `i + 1 > j - 1` (`i + 1 = 1, j - 1 = 0`).
   `dp[i + 1][j - 1]` evaluates to `0` (which is correct for an empty substring between two adjacent identical characters). Ensure bounds checks or base matrix zero-fill handle this gracefully.
