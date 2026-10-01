# Problem 03: Longest Common Substring

* **Problem Links:** [GeeksforGeeks Longest Common Substring](https://www.geeksforgeeks.org/problems/longest-common-substring1449/1) / LeetCode Premium variant
* **Difficulty:** Medium
* **Pattern:** DP on Strings (Contiguous Streak Matching & Reset Invariant)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `str1` and `str2`, find the **length of the longest common substring**.

A **substring** is a **contiguous** sequence of characters within a string (unlike a subsequence, characters cannot be skipped).

### Example 1:
```text
Input: str1 = "ABCDGH", str2 = "ACDGHR"
Output: 4
Explanation: The longest common substring is "CDGH" with length 4.
```

### Example 2:
```text
Input: str1 = "ABC", str2 = "ACB"
Output: 1
Explanation: The longest common substrings are "A", "B", and "C", each of length 1.
```

### Example 3:
```text
Input: str1 = "XYZ", str2 = "ABC"
Output: 0
Explanation: No common characters exist, so the result is 0.
```

### Constraints:
* `1 <= str1.length(), str2.length() <= 1000`
* Both strings consist of uppercase/lowercase English letters.

---

## 2. Core Mental Model: Subsequence vs. Substring

Understanding the contrast between **Subsequence** (Problem 01) and **Substring** (Problem 03) is one of the most tested concepts in string interviews:

```text
+-------------------------------------------------------------------------------+
|                      LCS (Subsequence) vs. LCSubstring                         |
+-----------------------------+-------------------------------------------------+
| Aspect                      | Subsequence (LC 1143)  | Substring (Problem 03) |
+-----------------------------+------------------------+------------------------+
| Contiguity                  | Non-contiguous allowed | STRICTLY CONTIGUOUS    |
| Match (s1[i] == s2[j])      | 1 + dp[i-1][j-1]       | 1 + dp[i-1][j-1]       |
| Mismatch (s1[i] != s2[j])   | max(dp[i-1][j], dp[i][j-1]) | 0 (STREAK RESETS!)  |
| Final Answer Location       | Bottom-right dp[m][n]  | MAX of ANY dp[i][j]    |
+-----------------------------+------------------------+------------------------+
```

### 1. The Match Case (`str1[i - 1] == str2[j - 1]`):
* The character matches, so we extend the contiguous common substring ending at `(i - 1, j - 1)`:
  ```text
  dp[i][j] = 1 + dp[i - 1][j - 1]
  ```
* We update our global maximum: `maxLen = max(maxLen, dp[i][j])`.

### 2. The Mismatch Case (`str1[i - 1] != str2[j - 1]`):
* Since characters must be contiguous, any mismatch **breaks the chain**:
  ```text
  dp[i][j] = 0
  ```
* We do NOT carry over `max(dp[i-1][j], dp[i][j-1])` because a substring ending at `(i, j)` cannot span across a gap!

### 3. Why the Answer is NOT `dp[m][n]`:
* In Subsequence, `dp[m][n]` represents the cumulative result over all prefixes.
* In Substring, `dp[i][j]` specifically measures the length of the common substring **ending exactly at index `i` in `str1` and index `j` in `str2`**.
* The longest substring could end anywhere in the matrix (e.g. in the middle). Therefore, the answer is the **maximum value across the entire matrix**.

---

# PART 1: The Canonical DP Progression

---

### Step 1.1: Why Tabulation is Far Simpler than Recursion Here
In pure recursion for Substring, because a mismatch resets the count to `0`, the recursive function must take a 3rd parameter: `count` (the current ongoing streak).
```text
f(i, j, count)
```
When `str1[i] == str2[j]`, `count` increments: `f(i - 1, j - 1, count + 1)`.
When mismatch: `max(count, f(i - 1, j, 0), f(i, j - 1, 0))`.
This introduces a 3D state `O(m * n * min(m, n))`.

In **Bottom-Up Tabulation**, `dp[i][j]` is naturally defined as *"length of common substring ending at `str1[i-1]` and `str2[j-1]`"*. The 3rd parameter vanishes completely, leaving a clean **2D table `O(m * n)`**!

---

### Step 1.2: Bottom-Up Tabulation (`dp[m + 1][n + 1]`)

```java
public int longestCommonSubstrTabulation(String str1, String str2) {
    int m = str1.length();
    int n = str2.length();
    int[][] dp = new int[m + 1][n + 1];
    int maxLen = 0;

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                dp[i][j] = 1 + dp[i - 1][j - 1];
                maxLen = Math.max(maxLen, dp[i][j]);
            } else {
                dp[i][j] = 0; // Streak reset!
            }
        }
    }

    return maxLen;
}
```

* **Time Complexity:** `O(m * n)`.
* **Space Complexity:** `O(m * n)`.

---

### Step 1.3: Space Optimization with Two 1D Arrays (`prev` & `curr`)

Notice that `dp[i][j]` **only depends on `dp[i - 1][j - 1]`** (the top-left diagonal cell).
It never looks at earlier rows! We can compress the matrix into two 1D arrays of size `n + 1`:

```java
public int longestCommonSubstrTwoRows(String str1, String str2) {
    int m = str1.length();
    int n = str2.length();
    int[] prev = new int[n + 1];
    int maxLen = 0;

    for (int i = 1; i <= m; i++) {
        int[] curr = new int[n + 1]; // All cells initialize to 0 by default!
        for (int j = 1; j <= n; j++) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                curr[j] = 1 + prev[j - 1];
                maxLen = Math.max(maxLen, curr[j]);
            }
            // else: curr[j] is already 0, fulfilling the reset invariant!
        }
        prev = curr;
    }

    return maxLen;
}
```

* **Time Complexity:** `O(m * n)`.
* **Space Complexity:** `O(n)` auxiliary space.

---

### Step 1.4: Ultra Space Optimization: Single 1D Array with Reverse Traversal

Can we reduce space to a **single 1D array** of size `n + 1` without even needing `curr`?

**Yes! By iterating `j` backwards (from `n` down to `1`):**
* In forward iteration (`j = 1` to `n`), updating `dp[j]` overwrites the value before `dp[j + 1]` can read its diagonal `dp[j]`.
* In reverse iteration (`j = n` down to `1`), when calculating `dp[j]`, `dp[j - 1]` has **not yet been updated** for row `i`, so it still holds the previous row's value `dp[i - 1][j - 1]`!
* Crucial detail: On mismatch, we must explicitly reset `dp[j] = 0` (unlike the two-row version where `new int[]` did it automatically).

```java
public int longestCommonSubstrSingleRow(String str1, String str2) {
    int m = str1.length();
    int n = str2.length();
    int[] dp = new int[n + 1];
    int maxLen = 0;

    for (int i = 1; i <= m; i++) {
        // Iterate RIGHT to LEFT to preserve previous row's diagonal values!
        for (int j = n; j >= 1; j--) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                dp[j] = 1 + dp[j - 1]; // dp[j - 1] is from row i - 1!
                maxLen = Math.max(maxLen, dp[j]);
            } else {
                dp[j] = 0; // Explicitly reset stale value from previous row!
            }
        }
    }

    return maxLen;
}
```

* **Time Complexity:** `O(m * n)`.
* **Space Complexity:** `O(n)` single array (can be made `O(min(m, n))` by swapping if `m < n`).

---

# PART 2: Printing the Actual Longest Common Substring

Unlike LCS (which required walking backward through the 2D table), printing the **Longest Common Substring** is practically free!

### The O(1) Reconstruction Insight:
Whenever `dp[i][j]` updates `maxLen`, record the ending index `i`:
```java
if (curr[j] > maxLen) {
    maxLen = curr[j];
    endIndex = i - 1; // End index in str1
}
```
The longest common substring in `str1` starts at `endIndex - maxLen + 1` and ends at `endIndex`:
```java
String longestSubstring = str1.substring(endIndex - maxLen + 1, endIndex + 1);
```
* **No backtracking needed!**
* Extraction time: `O(maxLen)` string slice.

---

# PART 3: Comparison Table

| Approach | Time Complexity | Auxiliary Space | Technique | Best Use Case |
|---|---|---|---|---|
| **1. 2D Tabulation** | `O(m * n)` | `O(m * n)` | Full Matrix `dp[m+1][n+1]` | Best for visualization and debugging |
| **2. Two 1D Arrays** | `O(m * n)` | `O(n)` | Rolling `prev` and `curr` | ⭐ **User Solution / Cleanest Interview Code** |
| **3. Single 1D Array (Reverse)** | `O(m * n)` | `O(min(m, n))` | Right-to-left inner loop `j = n..1` | ⭐ **Memory-optimal competitive programming** |
| **4. Substring Extraction** | `O(m * n)` | `O(n)` | Track `endIndex` alongside `maxLen` | Instant string printing without backwalk |

---

# PART 4: Summary Checklist

1. [x] **Match:** `dp[i][j] = 1 + dp[i - 1][j - 1]`.
2. [x] **Mismatch:** `dp[i][j] = 0` (streak resets; never carry over from top or left).
3. [x] **Answer:** Global maximum of all cells (`max(dp[i][j])`), NOT `dp[m][n]`.
4. [x] **Space Optimization:** Right-to-left iteration allows a single 1D array.
