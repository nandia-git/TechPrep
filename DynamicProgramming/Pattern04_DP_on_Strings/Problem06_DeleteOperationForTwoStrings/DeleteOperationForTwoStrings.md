# Problem 06: Delete Operation for Two Strings

* **Problem Links:** [LeetCode 583 - Delete Operation for Two Strings](https://leetcode.com/problems/delete-operation-for-two-strings/)
* **Difficulty:** Medium
* **Pattern:** DP on Strings (LCS Complement & Direct Deletion Edit Distance)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `word1` and `word2`, return the **minimum number of steps** required to make `word1` and `word2` the same.

In one step, you can **delete exactly one character** in either string.

### Example 1:
```text
Input: word1 = "sea", word2 = "eat"
Output: 2
Explanation: You need one step to make "sea" to "ea" and one step to make "eat" to "ea".
```

### Example 2:
```text
Input: word1 = "leetcode", word2 = "etco"
Output: 4
Explanation: Remove 'l', 'e', 'd', 'e' from "leetcode" to get "etco" (4 deletions), and 0 deletions from "etco".
Total = 4 + 0 = 4.
```

### Constraints:
* `1 <= word1.length, word2.length <= 500`
* `word1` and `word2` consist of only lowercase English letters.

---

## 2. Core Mental Model: The LCS Complement

To make two strings identical using **only deletions**, what characters should remain?

```text
+-------------------------------------------------------------------------------+
|                      THE LCS COMPLEMENT THEOREM                               |
+-------------------------------------------------------------------------------+
|                                                                               |
|   1. When you delete characters from word1, the remaining string is a         |
|      SUBSEQUENCE of word1.                                                    |
|                                                                               |
|   2. When you delete characters from word2, the remaining string is a         |
|      SUBSEQUENCE of word2.                                                    |
|                                                                               |
|   3. Since both remaining strings must be IDENTICAL, the resulting string     |
|      must be a COMMON SUBSEQUENCE of both word1 and word2!                    |
|                                                                               |
|   4. To MINIMIZE total deletions, we must MAXIMIZE the number of characters   |
|      we keep!                                                                 |
|                                                                               |
|   5. The maximum number of characters we can keep is strictly:                |
|      LCS(word1, word2).                                                       |
|                                                                               |
|   Deletions from word1 = m - LCS(word1, word2)                                |
|   Deletions from word2 = n - LCS(word1, word2)                                |
|                                                                               |
|   Total Deletions = (m - LCS) + (n - LCS)                                     |
|                   = m + n - 2 * LCS(word1, word2)                             |
|                                                                               |
+-------------------------------------------------------------------------------+
```

### Visual Example:
```text
word1 = "s  e  a"    (m = 3)
word2 = "   e  a  t" (n = 3)

LCS   = "   e  a"    (len = 2)

Delete from word1: 's' (3 - 2 = 1 deletion)
Delete from word2: 't' (3 - 2 = 1 deletion)
Total Deletions = 1 + 1 = 2 = (3 + 3 - 2 * 2).
```

---

## 3. Deep Walkthrough of User's Solutions

The user provided the complete 4-stage DP hierarchy using the LCS Reduction:

```text
Formula: MinDistance(word1, word2) = m + n - 2 * LCS(word1, word2)
```

### Stage 1: Pure Recursion
* Base Case: When either pointer `< 0`, `LCS = 0`.
* Transitions:
  - If characters match: `1 + lcs(i-1, j-1)`.
  - If mismatch: `max(lcs(i-1, j), lcs(i, j-1))`.
* Final Return: `l1 + l2 - 2 * common`.
* Time Complexity: `O(2^(m+n))`
* Space Complexity: `O(m+n)` recursion stack.

### Stage 2: Top-Down Memoization
* Table: `dp[l1][l2]` initialized to `-1`.
* Stores previously solved states `(index1, index2)` to eliminate overlapping subproblems.
* Time Complexity: `O(m * n)`
* Space Complexity: `O(m * n)` table + `O(m+n)` call stack.

### Stage 3: Bottom-Up Tabulation (1-Based Indexing)
* Table: `dp[l1+1][l2+1]`.
* Row 0 and Col 0 initialized to `0`.
* Iterate `i` from `1` to `l1`, `j` from `1` to `l2`.
* Time Complexity: `O(m * n)`
* Space Complexity: `O(m * n)`

### Stage 4: 2-Row Space Optimization (User's Sol 4)
* Keeps `prev` (row `i-1`) and `curr` (row `i`).
* On match: `curr[j] = 1 + prev[j-1]`.
* On mismatch: `curr[j] = max(prev[j], curr[j-1])`.
* Final Return: `l1 + l2 - 2 * prev[l2]`.
* Time Complexity: `O(m * n)`
* Space Complexity: `O(n)`

---

## 4. Alternative Perspective: Direct Deletion DP (Bridge to Edit Distance)

While the LCS reduction is elegant, interviews often use this problem as a direct warm-up for **LeetCode 72: Edit Distance**.

An interviewer may ask:
> *"Can you solve this directly by counting deletions without computing LCS as an intermediate step?"*

### State Definition:
Let `dp[i][j]` = minimum deletions to make prefixes `word1[0..i-1]` and `word2[0..j-1]` identical.

### Base Cases:
* `dp[i][0] = i`: To match with an empty `word2`, we must delete all `i` characters from `word1`.
* `dp[0][j] = j`: To match an empty `word1` with `word2`, we must delete all `j` characters from `word2`.
* `dp[0][0] = 0`.

### Transitions:
* **If `word1[i-1] == word2[j-1]`:**
  Characters match! No deletion needed for this position:
  ```text
  dp[i][j] = dp[i - 1][j - 1]
  ```
* **If `word1[i-1] != word2[j-1]`:**
  We must delete a character. We have two choices:
  1. Delete `word1[i-1]` -> remaining subproblem is `(i-1, j)`. Cost = `1 + dp[i-1][j]`.
  2. Delete `word2[j-1]` -> remaining subproblem is `(i, j-1)`. Cost = `1 + dp[i][j-1]`.
  ```text
  dp[i][j] = 1 + min(dp[i - 1][j], dp[i][j - 1])
  ```

### Direct DP Tabulation Code:
```java
int m = word1.length(), n = word2.length();
int[][] dp = new int[m + 1][n + 1];

for (int i = 0; i <= m; i++) dp[i][0] = i;
for (int j = 0; j <= n; j++) dp[0][j] = j;

for (int i = 1; i <= m; i++) {
    for (int j = 1; j <= n; j++) {
        if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
            dp[i][j] = dp[i - 1][j - 1];
        } else {
            dp[i][j] = 1 + Math.min(dp[i - 1][j], dp[i][j - 1]);
        }
    }
}
return dp[m][n];
```

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Base Case Setup | When to Use in Interviews |
|---|---|---|---|---|
| **LCS Reduction (User's Sol 4)** | `O(m * n)` | `O(n)` | `0` across row 0 & col 0 | Recommended for speed; demonstrates pattern reuse |
| **Direct Deletion DP** | `O(m * n)` | `O(m * n)` | `dp[i][0] = i`, `dp[0][j] = j` | Crucial for transitioning directly to Edit Distance (LC 72) |
| **Direct DP (1D Space)** | `O(m * n)` | `O(n)` | Requires tracking previous diagonal | Ultimate space optimization follow-up |

---

## 6. Sibling Problems: The String Transformation Spectrum

Notice how the string DP problems connect into a unified continuum:

```text
+---------------------------------------------------------------------------------+
|                         STRING ALIGNMENT & DISTANCE CONTINUUM                   |
+---------------------+-------------------------------+---------------------------+
| Problem             | Allowed Operations            | Formula / Recurrence      |
+---------------------+-------------------------------+---------------------------+
| LC 1143: LCS        | None (match vs skip)          | max(match, skip)          |
| LC 516:  LPS        | Symmetrical subsequence       | LCS(s, reverse(s))        |
| LC 1312: Min Insert | Insert anywhere               | n - LPS(s)                |
| LC 583:  Min Delete | Delete anywhere in 2 strings  | m + n - 2 * LCS(s1, s2)   |
| LC 1092: SCS        | Shortest Common Supersequence | m + n - LCS(s1, s2)       |
| LC 72:   Edit Dist  | Insert, Delete, Replace       | min(ins, del, rep)        |
+---------------------+-------------------------------+---------------------------+
```

---

## 7. Subtle Pitfalls & Edge Cases

1. **Identical Strings (`word1 == word2`):**
   `LCS = m`, result = `m + m - 2 * m = 0`.
2. **Completely Disjoint Strings (`"abc"`, `"def"`):**
   `LCS = 0`, result = `3 + 3 - 0 = 6` (delete all characters from both strings).
3. **One String Empty (`""`, `"abc"`):**
   `LCS = 0`, result = `0 + 3 - 0 = 3` (delete all from non-empty string).
4. **One String is Subsequence of the Other (`"leetcode"`, `"etco"`):**
   `LCS = 4`, result = `8 + 4 - 2 * 4 = 4`.
