# Problem 05: Minimum Insertion Steps to Make a String Palindrome

* **Problem Links:** [LeetCode 1312 - Minimum Insertion Steps to Make a String Palindrome](https://leetcode.com/problems/minimum-insertion-steps-to-make-a-string-palindrome/)
* **Difficulty:** Medium
* **Pattern:** DP on Strings (LPS Skeleton & Dual Symmetrical Insertion)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given a string `s`. In one step you can insert any character at any position of the string.

Return the **minimum number of steps** to make `s` a palindrome.

A **palindrome** is a string that reads the same backward as forward.

### Example 1:
```text
Input: s = "zzazz"
Output: 0
Explanation: The string "zzazz" is already a palindrome we do not need to insert any character.
```

### Example 2:
```text
Input: s = "mbadm"
Output: 2
Explanation: String can be "mbdadbm" or "mdbabdm" by inserting 2 characters.
```

### Example 3:
```text
Input: s = "leetcode"
Output: 5
Explanation: Inserting 5 characters the string becomes "leetcodocteel".
```

### Constraints:
* `1 <= s.length <= 500`
* `s` consists of lowercase English letters.

---

## 2. Core Mental Model: The Palindromic Skeleton

The fundamental observation that makes this problem trivial once Problem 04 is mastered:

```text
+-------------------------------------------------------------------------------+
|                      THE PALINDROMIC SKELETON THEOREM                         |
+-------------------------------------------------------------------------------+
|                                                                               |
|   Any string s has a Longest Palindromic Subsequence (LPS).                   |
|   These LPS characters are ALREADY in valid palindromic balance!              |
|                                                                               |
|   Example: s = "m  b  a  d  m"                                                |
|   LPS(s)     = "m     a     m"   (length = 3)                                 |
|                                                                               |
|   The remaining characters: {'b', 'd'} are UNPAIRED (count = 5 - 3 = 2).      |
|                                                                               |
|   To make s a palindrome with MINIMAL insertions:                             |
|   1. Leave the LPS skeleton intact.                                           |
|   2. For each unpaired character, insert its matching twin on the opposite    |
|      side of the palindrome axis!                                             |
|                                                                               |
|   Result:                                                                     |
|     Minimum Insertions = Total Length - Length of LPS                         |
|                        = n - LPS(s)                                           |
|                        = n - LCS(s, reverse(s))                               |
|                                                                               |
+-------------------------------------------------------------------------------+
```

### Why Can't We Do It in Fewer Than `n - LPS(s)` Insertions?
1. Suppose we add `k` characters to `s` to create a palindrome `P` of length `n + k`.
2. `s` is a subsequence of `P`.
3. Since `P` is a palindrome, the longest palindromic subsequence of `P` is `P` itself (length `n + k`).
4. Any palindromic subsequence of `s` is also a palindromic subsequence of `P`.
5. Each insertion can increase the length of the longest palindromic subsequence by at most `1`.
6. Therefore: `n + k <= LPS(s) + 2k`, which implies `k >= n - LPS(s)`.
7. Thus, the minimum `k` is strictly `n - LPS(s)`.

---

## 3. Deep Walkthrough of User's Solutions

The user provided the complete 4-stage DP hierarchy via the LCS reduction:

```text
Formula: MinInsertions(s) = n - LCS(s, reverse(s))
```

### Stage 1: Pure Recursion
* Base Case: When either pointer `< 0`, length of LCS is `0`.
* Transitions: If characters match, `1 + recurse(i-1, j-1)`. Otherwise, `max(recurse(i-1, j), recurse(i, j-1))`.
* Final Return: `n - lcsHelper(n - 1, n - 1, s, rev)`.
* Time Complexity: `O(2^(2n))`
* Space Complexity: `O(n)` call stack.

### Stage 2: Top-Down Memoization
* Table: `dp[n][n]` initialized to `-1`.
* Reuses previously computed subproblems across recursion branches.
* Time Complexity: `O(n^2)`
* Space Complexity: `O(n^2)` table + `O(n)` call stack.

### Stage 3: Bottom-Up Tabulation
* Table: `dp[n+1][n+1]` with 1-based indexing.
* Row 0 and Col 0 initialized to `0`.
* Time Complexity: `O(n^2)`
* Space Complexity: `O(n^2)`

### Stage 4: 2-Row Space Optimization (User's Sol 4)
* Keeps only `prev` (row `i-1`) and `curr` (row `i`).
* On match: `curr[j] = 1 + prev[j-1]`.
* On mismatch: `curr[j] = max(prev[j], curr[j-1])`.
* Final Return: `n - prev[n]`.
* Time Complexity: `O(n^2)`
* Space Complexity: `O(n)`

---

## 4. Alternative Mental Model: Direct Interval DP

An interviewer may ask:
> *"Can you solve this directly by counting insertions on s, without computing LCS or allocating a reversed string?"*

### State Definition:
Let `dp[i][j]` = minimum insertions to make substring `s[i ... j]` a palindrome.

### Base Cases:
* `dp[i][i] = 0` (a single character is already a palindrome of length 1, 0 insertions needed).
* `dp[i][j] = 0` for `i > j` (empty string).

### Transitions:
* **If `s[i] == s[j]`:**
  The outer characters already match! They balance each other across the palindrome center.
  ```text
  dp[i][j] = dp[i + 1][j - 1]
  ```
* **If `s[i] != s[j]`:**
  We have two choices to balance the ends:
  1. Insert a character matching `s[i]` at the right end (after `j`): remaining subproblem is `s[i+1 ... j]`.
  2. Insert a character matching `s[j]` at the left end (before `i`): remaining subproblem is `s[i ... j-1]`.
  We take the minimum of both choices, plus `1` for the inserted character:
  ```text
  dp[i][j] = 1 + min(dp[i + 1][j], dp[i][j - 1])
  ```

### Order of Computation:
Since `dp[i][j]` depends on `dp[i + 1][*]` (the row below), fill `i` from `n - 1` down to `0` and `j` from `i + 1` to `n - 1`:

```java
int n = s.length();
int[][] dp = new int[n][n];

for (int i = n - 1; i >= 0; i--) {
    for (int j = i + 1; j < n; j++) {
        if (s.charAt(i) == s.charAt(j)) {
            dp[i][j] = dp[i + 1][j - 1];
        } else {
            dp[i][j] = 1 + Math.min(dp[i + 1][j], dp[i][j - 1]);
        }
    }
}
return dp[0][n - 1];
```

---

## 5. Follow-Up: Reconstructing the Shortest Palindrome

In interview rounds, you may be asked not just for the *count* of insertions, but to **output the resulting shortest palindrome string**.

### Two-Pointer Construction Algorithm:
1. Run Direct Interval DP to fill `dp[n][n]`.
2. Use two pointers `i = 0, j = n - 1` with a `StringBuilder` for left and right halves:
   * If `i == j`: append `s[i]` to left half, break.
   * If `s[i] == s[j]`: append `s[i]` to left, `s[j]` to right, move `i++`, `j--`.
   * Else if `dp[i + 1][j] < dp[i][j - 1]`:
     - Meaning: cheaper to insert `s[i]` on right.
     - Append `s[i]` to left and right, move `i++`.
   * Else:
     - Cheaper to insert `s[j]` on left.
     - Append `s[j]` to left and right, move `j--`.
3. Concatenate `left + reverse(right)`.

---

## 6. Sibling Problem: Minimum Deletions to Make a Palindrome

A very common interview follow-up:
> *"What is the minimum number of DELETIONS to make a string a palindrome?"*

**Answer:** It is **EXACTLY the same formula**:
```text
Min Deletions = n - LPS(s)
```
* **Insertions:** We keep the LPS skeleton and insert twins for the `n - LPS(s)` unpaired characters.
* **Deletions:** We keep the LPS skeleton and delete the `n - LPS(s)` unpaired characters.
* Both operations target the exact same unpaired set!

---

## 7. Comparison Table

| Approach | Time Complexity | Space Complexity | Extra String Allocation? | Interview Recommendation |
|---|---|---|---|---|
| **LCS Reduction (User's Sol 4)** | `O(n^2)` | `O(n)` | Yes (`reverse(s)`) | Standard & fastest to implement |
| **Direct Interval DP** | `O(n^2)` | `O(n^2)` or `O(n)` | No | Highly praised; shows first-principles mastery |
| **Shortest Palindrome Generator** | `O(n^2)` | `O(n^2)` | Reconstructs string | Essential for "Print/Reconstruct" follow-ups |

---

## 8. Subtle Edge Cases

1. **Already Palindrome (`s = "zzazz"`):**
   `LPS = 5`, insertions = `5 - 5 = 0`.
2. **Single Character (`s = "a"`):**
   `LPS = 1`, insertions = `1 - 1 = 0`.
3. **Two Distinct Characters (`s = "ab"`):**
   `LPS = 1`, insertions = `2 - 1 = 1` (insert 'b' -> "bab" or 'a' -> "aba").
4. **All Distinct Characters (`s = "abc"`):**
   `LPS = 1`, insertions = `3 - 1 = 2` ("abcba").
