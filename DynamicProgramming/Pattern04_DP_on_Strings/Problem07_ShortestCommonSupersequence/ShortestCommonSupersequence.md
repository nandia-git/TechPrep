# Problem 07: Shortest Common Supersequence (SCS)

* **Problem Links:** [LeetCode 1092 - Shortest Common Supersequence](https://leetcode.com/problems/shortest-common-supersequence/)
* **Difficulty:** Hard
* **Pattern:** DP on Strings (LCS Dual, Direct SCS DP, Two-Pointer Merge & Hirschberg's Algorithm)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `str1` and `str2`, return the **shortest string** that has both `str1` and `str2` as **subsequences**. If there are multiple valid strings, return **any of them**.

A string `s` is a **subsequence** of string `t` if deleting some number of characters from `t` (possibly 0) results in the string `s`.

A string `S` is a **supersequence** of string `T` if `T` is a subsequence of `S`.

### Example 1:
```text
Input: str1 = "abac", str2 = "cab"
Output: "cabac"
Explanation: 
str1 = "abac" is a subsequence of "cabac" because we can underline: "c a b a c" -> "abac".
str2 = "cab" is a subsequence of "cabac" because we can underline:  "c a b a c" -> "cab".
The length of "cabac" is 5, which is the shortest possible length.
```

### Example 2:
```text
Input: str1 = "aaaaaaaa", str2 = "aaaaaaaa"
Output: "aaaaaaaa"
```

### Constraints:
* `1 <= str1.length, str2.length <= 1000`
* `str1` and `str2` consist of lowercase English letters.

---

## 2. Core Mental Model: The SCS-LCS Duality

Understanding the mathematical relationship between the **Shortest Common Supersequence (SCS)** and the **Longest Common Subsequence (LCS)** is the foundational insight:

```text
+-------------------------------------------------------------------------------+
|                      THE SCS - LCS DUALITY THEOREM                            |
+-------------------------------------------------------------------------------+
|                                                                               |
|   Let m = str1.length(), n = str2.length().                                   |
|                                                                               |
|   1. In any common supersequence S, both str1 and str2 must appear as         |
|      subsequences.                                                            |
|                                                                               |
|   2. Characters that str1 and str2 SHARE in identical relative order          |
|      form a COMMON SUBSEQUENCE.                                               |
|                                                                               |
|   3. To minimize the length of S, shared characters should only be written    |
|      ONCE instead of being duplicated!                                        |
|                                                                               |
|   4. To maximize the number of characters written only once, we must          |
|      maximize the size of the shared set: that is precisely LCS(str1, str2).   |
|                                                                               |
|   5. Characters NOT in LCS:                                                   |
|      - Unique to str1: m - LCS(str1, str2) characters                         |
|      - Unique to str2: n - LCS(str1, str2) characters                         |
|                                                                               |
|   Length of Shortest Common Supersequence:                                    |
|     Length(SCS) = Shared + Unique_1 + Unique_2                                |
|                 = LCS + (m - LCS) + (n - LCS)                                 |
|                 = m + n - LCS(str1, str2)                                     |
|                                                                               |
+-------------------------------------------------------------------------------+
```

---

## 3. Five Distinct Solution Strategies

Unlike simpler problems where only one DP formulation exists, SCS can be approached from **five completely different angles**:

```text
+---------------------------------------------------------------------------------------------------------+
|                                    5 ARCHITECTURAL APPROACHES TO SCS                                    |
+-----------------------------------+-----------------------------------+---------------------------------+
| Strategy                          | Core Mechanism                    | Primary Advantage               |
+-----------------------------------+-----------------------------------+---------------------------------+
| 1. LCS Table + Backwalk           | Build LCS table, walk (m,n)->(0,0)| Standard optimal interview code |
| 2. Direct SCS DP Table            | scs[i][j] = 1 + min(up, left)     | Solves SCS without LCS concept  |
| 3. Two Pointers + LCS String      | Extract LCS, merge str1 & str2    | Clean modular separation        |
| 4. Top-Down String Memoization    | Recursive string choice scs(i, j) | Most intuitive pure recursion   |
| 5. Hirschberg's Algorithm         | Divide & Conquer DP               | O(min(m, n)) Space (Genomics)   |
+-----------------------------------+-----------------------------------+---------------------------------+
```

---

### Strategy 1: 2D LCS Table + Backwalking (Standard Solution)

**Mental Model:** Compute the standard `dp[m+1][n+1]` LCS table. Then trace from `(m, n)` backwards down to `(0, 0)`.

```text
At cell (i, j):
1. If str1[i-1] == str2[j-1]:
   - Match! Character belongs to LCS.
   - Emit str1[i-1] ONCE into buffer.
   - Move diagonally: i--, j--.
2. If str1[i-1] != str2[j-1]:
   - Mismatch! Follow the path with LARGER LCS:
     * If dp[i-1][j] >= dp[i][j-1]: emit str1[i-1], move UP: i--.
     * Else:                         emit str2[j-1], move LEFT: j--.
3. Boundary:
   - When i == 0: drain remaining str2 (emit str2[j-1], j--).
   - When j == 0: drain remaining str1 (emit str1[i-1], i--).
4. Reverse the accumulated buffer and return.
```

```java
public static String shortestCommonSupersequence(String str1, String str2) {
    int m = str1.length(), n = str2.length();
    int[][] dp = new int[m + 1][n + 1];

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                dp[i][j] = 1 + dp[i - 1][j - 1];
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
    }

    int i = m, j = n;
    StringBuilder sb = new StringBuilder();
    while (i > 0 && j > 0) {
        if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
            sb.append(str1.charAt(i - 1));
            i--; j--;
        } else if (dp[i - 1][j] >= dp[i][j - 1]) {
            sb.append(str1.charAt(i - 1));
            i--;
        } else {
            sb.append(str2.charAt(j - 1));
            j--;
        }
    }
    while (i > 0) { sb.append(str1.charAt(i - 1)); i--; }
    while (j > 0) { sb.append(str2.charAt(j - 1)); j--; }

    return sb.reverse().toString();
}
```

* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n)` table

---

### Strategy 2: Direct SCS DP (Without LCS Reduction)

**Mental Model:** What if we never mention LCS? Can we define a DP table directly on the **length of the SCS**?

Let `scs[i][j]` = length of the shortest common supersequence of prefixes `str1[0..i-1]` and `str2[0..j-1]`.

#### Base Cases:
* `scs[i][0] = i`: To cover prefix `str1[0..i-1]` and an empty string, we must include all `i` characters of `str1`.
* `scs[0][j] = j`: To cover an empty string and prefix `str2[0..j-1]`, we must include all `j` characters of `str2`.
* `scs[0][0] = 0`.

#### Recurrence Relation:
* If `str1[i-1] == str2[j-1]`:
  The characters match! We only need to write this character once:
  ```text
  scs[i][j] = 1 + scs[i-1][j-1]
  ```
* If `str1[i-1] != str2[j-1]`:
  We must choose whether to emit `str1[i-1]` or `str2[j-1]`. Since we want the **shortest** supersequence, we take the **minimum**:
  ```text
  scs[i][j] = 1 + min(scs[i-1][j], scs[i][j-1])
  ```

```text
+-------------------------------------------------------------------------------+
|                       LCS RECURRENCE vs. DIRECT SCS RECURRENCE                |
+-----------------------+-------------------------------------------------------+
| Longest Common Subseq | dp[i][j]  = (match) ? 1 + dp[i-1][j-1]                |
| (Maximize Length)     |                     : max(dp[i-1][j], dp[i][j-1])     |
+-----------------------+-------------------------------------------------------+
| Shortest Common Super | scs[i][j] = (match) ? 1 + scs[i-1][j-1]               |
| (Minimize Length)     |                     : 1 + min(scs[i-1][j], scs[i][j-1])|
+-----------------------+-------------------------------------------------------+
```

#### Backwalking the Direct SCS Table:
When backtracking, on mismatch we move toward the **smaller** neighbor `min(scs[i-1][j], scs[i][j-1])`:

```java
public static String shortestCommonSupersequenceDirectDP(String str1, String str2) {
    int m = str1.length(), n = str2.length();
    int[][] scs = new int[m + 1][n + 1];

    for (int i = 0; i <= m; i++) scs[i][0] = i;
    for (int j = 0; j <= n; j++) scs[0][j] = j;

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                scs[i][j] = 1 + scs[i - 1][j - 1];
            } else {
                scs[i][j] = 1 + Math.min(scs[i - 1][j], scs[i][j - 1]);
            }
        }
    }

    int i = m, j = n;
    StringBuilder sb = new StringBuilder();
    while (i > 0 && j > 0) {
        if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
            sb.append(str1.charAt(i - 1));
            i--; j--;
        } else if (scs[i - 1][j] <= scs[i][j - 1]) {
            // Path through str1 had smaller/equal SCS length
            sb.append(str1.charAt(i - 1));
            i--;
        } else {
            sb.append(str2.charAt(j - 1));
            j--;
        }
    }
    while (i > 0) { sb.append(str1.charAt(i - 1)); i--; }
    while (j > 0) { sb.append(str2.charAt(j - 1)); j--; }

    return sb.reverse().toString();
}
```

* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n)`

---

### Strategy 3: Two Pointers + Precomputed LCS String

**Mental Model:** Decouple the algorithmic logic into two clean, independent stages:
1. **Stage 1 (Algorithm):** Compute the LCS string `lcs` using standard LCS reconstruction.
2. **Stage 2 (Two-Pointer Linear Merge):** Treat the characters of `lcs` as fixed "synchronization pins" (anchors). Use two pointers `p1` on `str1` and `p2` on `str2`:
   - For each character `c` in `lcs`:
     - Advance `p1`, writing all characters of `str1` encountered until `str1[p1] == c`.
     - Advance `p2`, writing all characters of `str2` encountered until `str2[p2] == c`.
     - Write the anchor `c` **once**.
     - Advance `p1++`, `p2++`.
   - Append the tails of `str1` and `str2`.

```text
Example: str1 = "abac", str2 = "cab"
LCS = "ab"

Anchor 1: 'a'
- str1 before 'a': none
- str2 before 'a': 'c'  -> emit 'c'
- emit anchor 'a'       -> buffer: "ca"

Anchor 2: 'b'
- str1 before 'b': none
- str2 before 'b': none
- emit anchor 'b'       -> buffer: "cab"

Remaining Tails:
- str1 tail: "ac"       -> emit 'a', 'c'
- str2 tail: none
Result: "cabac"
```

```java
public static String shortestCommonSupersequenceTwoPointers(String str1, String str2) {
    String lcs = getLCSString(str1, str2);
    StringBuilder sb = new StringBuilder();
    int p1 = 0, p2 = 0;

    for (int k = 0; k < lcs.length(); k++) {
        char target = lcs.charAt(k);
        while (p1 < str1.length() && str1.charAt(p1) != target) {
            sb.append(str1.charAt(p1++));
        }
        while (p2 < str2.length() && str2.charAt(p2) != target) {
            sb.append(str2.charAt(p2++));
        }
        sb.append(target); // Emit shared LCS anchor once
        p1++;
        p2++;
    }

    while (p1 < str1.length()) sb.append(str1.charAt(p1++));
    while (p2 < str2.length()) sb.append(str2.charAt(p2++));

    return sb.toString();
}
```

* **Time Complexity:** `O(m * n)` for LCS + `O(m + n)` for two-pointer merge.
* **Space Complexity:** `O(m * n)` for LCS table.
* **Why Interviewers Love This:** Exceptional modularity. You can reuse your tested `getLCSString()` method without modifying its internal traversal logic.

---

### Strategy 4: Top-Down Recursion with String Memoization

**Mental Model:** Formulate pure recursion that directly returns the SCS string:
`scs(i, j)` = the shortest common supersequence for `str1[0..i]` and `str2[0..j]`.

```java
private static String scsMemoHelper(String s1, String s2, int i, int j, String[][] memo) {
    if (i < 0) return s2.substring(0, j + 1);
    if (j < 0) return s1.substring(0, i + 1);
    if (memo[i][j] != null) return memo[i][j];

    if (s1.charAt(i) == s2.charAt(j)) {
        memo[i][j] = scsMemoHelper(s1, s2, i - 1, j - 1, memo) + s1.charAt(i);
    } else {
        String take1 = scsMemoHelper(s1, s2, i - 1, j, memo) + s1.charAt(i);
        String take2 = scsMemoHelper(s1, s2, i, j - 1, memo) + s2.charAt(j);
        memo[i][j] = (take1.length() <= take2.length()) ? take1 : take2;
    }
    return memo[i][j];
}
```

* **Time Complexity:** `O(m * n * (m + n))` due to string copying at each state.
* **Space Complexity:** `O(m * n * (m + n))` memoization table of strings.
* **Verdict:** Great for conceptual understanding during initial whiteboard reasoning, but too slow for `m, n = 1000` due to string allocation overhead.

---

### Strategy 5: Deep Dive into Hirschberg's Algorithm (The O(min(m, n)) Space Breakthrough)

In 1975, Dan Hirschberg published a landmark algorithm for sequence alignment that solved one of the fundamental dilemmas in computer science:

#### 1. The Core Problem with Standard DP:
* To compute just the **length** of LCS or SCS, we only need **two 1D rows**: `O(n)` memory.
* But to reconstruct the **actual string**, standard backtracking requires keeping the entire `m * n` 2D table in memory!
* If `m = n = 50,000` (typical for DNA sequence alignment in genomics):
  `50,000 * 50,000 * 4 bytes = 10 Gigabytes of RAM` -> Immediate `OutOfMemoryError`!
* Can we reconstruct the full optimal alignment in `O(m * n)` time, but using only `O(min(m, n))` space?
* **Yes! That is Hirschberg's Algorithm.**

```text
+-------------------------------------------------------------------------------------------------+
|                                HIRSCHBERG'S DIVIDE & CONQUER GEOMETRY                           |
+-------------------------------------------------------------------------------------------------+
|                                                                                                 |
|   str1 is split in half at mid = m / 2:                                                         |
|   str1_left  = str1[0 ... mid - 1]                                                              |
|   str1_right = str1[mid ... m - 1]                                                              |
|                                                                                                 |
|   str2 (length n):                                                                              |
|   0                             k                             n                                 |
|   +-----------------------------+-----------------------------+                                 |
|   |         str2_left           |         str2_right          |                                 |
|   +-----------------------------+-----------------------------+                                 |
|                                                                                                 |
|   THE CORE QUESTION:                                                                            |
|   Where does the optimal alignment path cross row 'mid'?                                        |
|   Which column 'k' in str2 divides str2 into left and right subproblems?                        |
|                                                                                                 |
|   Total LCS(str1, str2) = LCS(str1_left, str2[0..k-1]) + LCS(str1_right, str2[k..n-1])         |
|                                                                                                 |
+-------------------------------------------------------------------------------------------------+
```

#### 2. How to Find the Optimal Split Point `k` in `O(n)` Space:
1. **Forward Space-Optimized DP on Left Half:**
   Run 2-row DP on `str1_left` and `str2`.
   Produces array `L1[j]` = length of `LCS(str1_left, str2[0 .. j-1])` for all `j` from `0` to `n`.
   Memory used: `O(n)`.
2. **Backward Space-Optimized DP on Right Half:**
   Run 2-row DP on reversed `str1_right` and reversed `str2`.
   Produces array `L2Rev[j]` = length of `LCS(str1_right, str2[j .. n-1])` for all `j` from `0` to `n`.
   Memory used: `O(n)`.
3. **Find the Maximum Crossing Score:**
   For every column `j` in `str2`:
   `score(j) = L1[j] + L2Rev[n - j]`
   Find the index `k` that maximizes `score(j)`:
   `optimalK = argmax(L1[j] + L2Rev[n - j])`.
4. **Divide and Conquer:**
   Now that we know the path MUST cross at `(mid, optimalK)`:
   * Recurse on left:  `hirschbergLCS(str1_left, str2[0 .. optimalK - 1])`
   * Recurse on right: `hirschbergLCS(str1_right, str2[optimalK .. n - 1])`
   * Combine: `leftResult + rightResult`.

#### 3. Mathematical Proof of Time Complexity:
Does the divide-and-conquer recursion blow up the time complexity? **No!**
* Level 0 (Root): Work done = `m * n` operations.
* Level 1: Left half has size `(m/2) * k`, right half has size `(m/2) * (n - k)`.
  Sum of work at Level 1 = `(m/2) * k + (m/2) * (n - k) = (m/2) * n = (1/2) * m * n`.
* Level 2: Work done = `(m/4) * n = (1/4) * m * n`.
* Total Work across all recursion levels:
  `Total = m * n * (1 + 1/2 + 1/4 + 1/8 + ...) <= 2 * m * n = O(m * n)`!

The work forms a converging geometric series capped at `2 * m * n`.
Therefore:
* **Time Complexity:** strictly `O(m * n)`.
* **Space Complexity:** strictly `O(min(m, n))` (call stack depth `log m`, and only two 1D rows of size `n` per level).

#### 4. Java Implementation of Hirschberg's Algorithm for SCS:
Once Hirschberg computes the LCS string in `O(min(m, n))` space, we perform the linear two-pointer merge (Strategy 3) to produce the Shortest Common Supersequence without ever storing a 2D matrix!

```java
public static String shortestCommonSupersequenceHirschberg(String str1, String str2) {
    if (str1 == null || str1.isEmpty()) return str2 == null ? "" : str2;
    if (str2 == null || str2.isEmpty()) return str1;

    // 1. Reconstruct LCS string in O(min(m, n)) space via Hirschberg
    String lcs = hirschbergLCS(str1, str2);

    // 2. Linear two-pointer merge around LCS anchors in O(m + n) space
    StringBuilder sb = new StringBuilder();
    int p1 = 0, p2 = 0;
    for (int k = 0; k < lcs.length(); k++) {
        char target = lcs.charAt(k);
        while (p1 < str1.length() && str1.charAt(p1) != target) sb.append(str1.charAt(p1++));
        while (p2 < str2.length() && str2.charAt(p2) != target) sb.append(str2.charAt(p2++));
        sb.append(target);
        p1++; p2++;
    }
    while (p1 < str1.length()) sb.append(str1.charAt(p1++));
    while (p2 < str2.length()) sb.append(str2.charAt(p2++));

    return sb.toString();
}

public static String hirschbergLCS(String s1, String s2) {
    int m = s1.length(), n = s2.length();
    if (m == 0 || n == 0) return "";
    if (m == 1) return s2.indexOf(s1.charAt(0)) != -1 ? s1 : "";

    int mid = m / 2;
    String s1Left = s1.substring(0, mid);
    String s1Right = s1.substring(mid);

    int[] L1 = getLcsLengths(s1Left, s2);
    String s1RightRev = new StringBuilder(s1Right).reverse().toString();
    String s2Rev = new StringBuilder(s2).reverse().toString();
    int[] L2Rev = getLcsLengths(s1RightRev, s2Rev);

    int maxScore = -1, optimalK = 0;
    for (int j = 0; j <= n; j++) {
        int score = L1[j] + L2Rev[n - j];
        if (score > maxScore) {
            maxScore = score;
            optimalK = j;
        }
    }

    return hirschbergLCS(s1Left, s2.substring(0, optimalK)) +
           hirschbergLCS(s1Right, s2.substring(optimalK));
}

private static int[] getLcsLengths(String s1, String s2) {
    int n = s2.length();
    int[] prev = new int[n + 1];
    for (int i = 1; i <= s1.length(); i++) {
        int[] curr = new int[n + 1];
        char c1 = s1.charAt(i - 1);
        for (int j = 1; j <= n; j++) {
            if (c1 == s2.charAt(j - 1)) curr[j] = 1 + prev[j - 1];
            else curr[j] = Math.max(prev[j], curr[j - 1]);
        }
        prev = curr;
    }
    return prev;
}
```

---

## 4. Comprehensive Architectural Comparison Table

| Approach | Time Complexity | Space Complexity | Output Type | Implementation Complexity | Best Used In |
|---|---|---|---|---|---|
| **1. LCS Table + Backwalk** | `O(m * n)` | `O(m * n)` | Full String | Low (standard) | Default interview choice; maximum performance |
| **2. Direct SCS DP Table** | `O(m * n)` | `O(m * n)` | Full String | Low-Medium | Explaining SCS without relying on LCS |
| **3. Two Pointers + LCS String** | `O(m * n)` | `O(m * n)` | Full String | Very Low | Modular code; easy to write & test independently |
| **4. Top-Down String Memo** | `O(m * n * (m+n))` | `O(m * n * (m+n))` | Full String | High overhead | Early interview discussion of brute force to DP |
| **5. Hirschberg's Algorithm** | `O(m * n)` | `O(min(m, n))` | Full String | Advanced | Bioinformatics / DNA alignment / Memory constrained |
| **6. Space-Optimized Length** | `O(m * n)` | `O(n)` | Length Only | Minimal | When only length is requested (`m, n <= 10^5`) |

---

## 5. Visual Step-by-Step Backwalk Trace

Let `str1 = "abac"`, `str2 = "cab"`.

### The LCS DP Matrix (`dp[i][j]`):
```text
       ""    c    a    b
""   [  0,   0,   0,   0 ]
a    [  0,   0,   1,   1 ]
b    [  0,   0,   1,   2 ]
a    [  0,   0,   1,   2 ]
c    [  0,   1,   1,   2 ]
```

### Trace Walk from `(4, 3)` to `(0, 0)`:

| Step | `i` | `j` | `str1[i-1]` | `str2[j-1]` | Condition | Emitted Char | Next `(i, j)` |
|---|---|---|---|---|---|---|---|
| 1 | 4 | 3 | `'c'` | `'b'` | Mismatch: `dp[3][3] (2) >= dp[4][2] (1)` | `'c'` | (3, 3) |
| 2 | 3 | 3 | `'a'` | `'b'` | Mismatch: `dp[2][3] (2) >= dp[3][2] (1)` | `'a'` | (2, 3) |
| 3 | 2 | 3 | `'b'` | `'b'` | **MATCH!** Shared LCS character | `'b'` | (1, 2) |
| 4 | 1 | 2 | `'a'` | `'a'` | **MATCH!** Shared LCS character | `'a'` | (0, 1) |
| 5 | 0 | 1 | `""` | `'c'` | Boundary: `i == 0`, drain `str2` | `'c'` | (0, 0) |

Reverse buffer: `'c'`, `'a'`, `'b'`, `'a'`, `'c'` -> **`"cabac"`** (Length = 5).

---

## 6. Edge Cases & Verification

1. **Identical Strings (`"abc"`, `"abc"`):**
   `LCS = 3`, SCS length = `3 + 3 - 3 = 3` ("abc").
2. **Completely Disjoint (`"abc"`, `"def"`):**
   `LCS = 0`, SCS length = `3 + 3 - 0 = 6` ("abcdef" or "defabc").
3. **One String is Subsequence of Another (`"abc"`, `"ab"`):**
   `LCS = 2`, SCS length = `3 + 2 - 2 = 3` ("abc").
4. **Single Character Match (`"a"`, `"a"`):** Output: `"a"`.
5. **Single Character Mismatch (`"a"`, `"b"`):** Output: `"ab"` or `"ba"` (length 2).
