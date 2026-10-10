# Problem 02: Print Longest Common Subsequence

* **LeetCode Link:** Problem variant of [LeetCode 1143](https://leetcode.com/problems/longest-common-subsequence/) / GfG Print LCS
* **Difficulty:** Medium
* **Pattern:** DP on Strings (2D Table Path Reconstruction & Backtracking)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `text1` and `text2`, return **any one string** that is the **longest common subsequence** of both strings.

If there are multiple valid longest common subsequences, returning any one of them is acceptable. If no common subsequence exists, return an empty string `""`.

### Example 1:
```text
Input: text1 = "abcde", text2 = "ace"
Output: "ace"
Explanation: "ace" has length 3 and is present in both strings.
```

### Example 2:
```text
Input: text1 = "abac", text2 = "cab"
Output: "ab"
Explanation: Both "ab" and "ac" are valid common subsequences of length 2.
```

### Example 3:
```text
Input: text1 = "abc", text2 = "def"
Output: ""
Explanation: No common characters exist.
```

### Constraints:
* `1 <= text1.length, text2.length <= 1000`
* `text1` and `text2` consist of only lowercase English letters.

---

## 2. Core Mental Model: Matrix Path Reconstruction

In **Problem 01 (LCS Length)**, we computed the 2D tabulation matrix `dp[m + 1][n + 1]`.

To **print** the actual subsequence, we don't need a new DP state! The full tabulation table already stores the exact path of optimal decisions. We simply **walk backward** from the bottom-right corner `(m, n)` to `(0, 0)`:

```text
                  text2 = "a   c   e"
                  j =  0   1   2   3
  text1 = "abcde"     ""  'a' 'c' 'e'
i = 0      ""       [[ 0,  0,  0,  0 ],
i = 1     'a'        [ 0,  1,  1,  1 ],
i = 2     'b'        [ 0,  1,  1,  1 ],
i = 3     'c'        [ 0,  1,  2,  2 ],
i = 4     'd'        [ 0,  1,  2,  2 ],
i = 5     'e'        [ 0,  1,  2,  3 ]]  <--- Start at (5, 3) = 3
```

### The Backtracking Rules:
At cell `(i, j)`:
1. **If characters match (`text1[i - 1] == text2[j - 1]`):**
   * This character was **picked** as part of the optimal LCS.
   * Add `text1[i - 1]` to our result.
   * Move diagonally up-left to `(i - 1, j - 1)`.
2. **If characters do not match (`text1[i - 1] != text2[j - 1]`):**
   * The character was **not picked**. One of the two strings was skipped.
   * Check which adjacent cell supplied the optimal score:
     * If `dp[i - 1][j] > dp[i][j - 1]`: Move **up** to `(i - 1, j)`.
     * Else (`dp[i][j - 1] >= dp[i - 1][j]`): Move **left** to `(i, j - 1)`.

Because we walked backward from the end, the characters are gathered in reverse. Reversing the string gives the final answer!

---

## 3. Deep Walkthrough of User's Solution

```java
public String reconstructLCS(String text1, String text2) {
    int m = text1.length();
    int n = text2.length();
    int[][] dp = new int[m + 1][n + 1];

    // Phase 1: Build the 2D Tabulation Table
    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[i][j] = 1 + dp[i - 1][j - 1];
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
    }

    // Phase 2: Backtrack from (m, n) to (0, 0)
    StringBuilder sb = new StringBuilder();
    int i = m, j = n;
    while (i > 0 && j > 0) {
        if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
            sb.append(text1.charAt(i - 1));
            i--;
            j--; // Diagonal step
        } else if (dp[i - 1][j] > dp[i][j - 1]) {
            i--; // Move up
        } else {
            j--; // Move left
        }
    }

    return sb.reverse().toString();
}
```

### Complexity Analysis:
* **Time Complexity:**
  * Building Table: `O(m * n)`
  * Backtracking Path: At each step, either `i` decreases or `j` decreases (or both). The loop runs at most `m + n` times => `O(m + n)`.
  * Total Time: `O(m * n) + O(m + n) = O(m * n)`.
* **Space Complexity:**
  * Requires the full 2D table `dp[m + 1][n + 1]` => `O(m * n)` auxiliary space.

---

## 4. Printing ALL Distinct Longest Common Subsequences

What happens when `dp[i - 1][j] == dp[i][j - 1]` on a mismatch?

Consider `text1 = "abac"` and `text2 = "cab"`:
* `LCS length = 2`.
* Both `"ab"` and `"ac"` are 100% valid longest common subsequences!
* In single-string backtracking:
  * If your code moves **left**, it finds one valid LCS (e.g. `"ab"`).
  * If your code moves **up**, it finds another valid LCS (e.g. `"ac"`).
  * Choosing either is fine when only one string is requested.

### The Algorithm to Generate ALL Distinct LCS Strings:
To collect every distinct longest common subsequence:
1. Build the standard `dp[m + 1][n + 1]` table.
2. Run a **recursive DFS with memoization** starting at `(m, n)`:
   * **If `s1[i - 1] == s2[j - 1]`:** The character must be part of the LCS. Recurse diagonally to `(i - 1, j - 1)`, and append `s1[i - 1]` to all returned subsequences.
   * **If `s1[i - 1] != s2[j - 1]`:**
     * If `dp[i - 1][j] >= dp[i][j - 1]`: Branch **up** to `(i - 1, j)`.
     * If `dp[i][j - 1] >= dp[i - 1][j]`: Branch **left** to `(i, j - 1)`.
     * Notice that when `dp[i - 1][j] == dp[i][j - 1]`, **both branches execute**!
   * Use a `Map<String, Set<String>> memo` where key is `"i,j"` to prune overlapping subpaths and avoid exponential re-computation.
   * Collect results in a `Set<String>` to eliminate duplicate strings.

### Complete Java Implementation:
```java
public List<String> printAllLCS(String text1, String text2) {
    if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) {
        return Collections.singletonList("");
    }

    int m = text1.length();
    int n = text2.length();
    int[][] dp = new int[m + 1][n + 1];

    // Step 1: Build the DP table
    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                dp[i][j] = 1 + dp[i - 1][j - 1];
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
            }
        }
    }

    if (dp[m][n] == 0) {
        return Collections.singletonList("");
    }

    // Step 2: Recursive DFS with Memoization to gather all distinct paths
    Map<String, Set<String>> memo = new HashMap<>();
    Set<String> allLCS = dfsAllLCS(m, n, text1, text2, dp, memo);

    List<String> result = new ArrayList<>(allLCS);
    Collections.sort(result); // Return in sorted order
    return result;
}

private Set<String> dfsAllLCS(int i, int j, String s1, String s2, int[][] dp, Map<String, Set<String>> memo) {
    // Base Case: reached boundary
    if (i == 0 || j == 0) {
        Set<String> base = new HashSet<>();
        base.add("");
        return base;
    }

    String key = i + "," + j;
    if (memo.containsKey(key)) {
        return memo.get(key);
    }

    Set<String> result = new HashSet<>();

    // Case 1: Match -> character must be included
    if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
        char ch = s1.charAt(i - 1);
        Set<String> sub = dfsAllLCS(i - 1, j - 1, s1, s2, dp, memo);
        for (String str : sub) {
            result.add(str + ch);
        }
    } else {
        // Case 2: Mismatch -> Explore all maximum directions
        // Move UP if top cell preserves max LCS
        if (dp[i - 1][j] >= dp[i][j - 1]) {
            result.addAll(dfsAllLCS(i - 1, j, s1, s2, dp, memo));
        }
        // Move LEFT if left cell preserves max LCS (Tie-break causes dual branch!)
        if (dp[i][j - 1] >= dp[i - 1][j]) {
            result.addAll(dfsAllLCS(i, j - 1, s1, s2, dp, memo));
        }
    }

    memo.put(key, result);
    return result;
}
```

* **Why Memoization is Essential:** Without `memo`, visiting overlapping cells with multiple ties causes exponential call duplication `O(2^(m + n))`. With memoization, each `(i, j)` cell's set of strings is computed at most once.

---

## 5. Micro-Optimization: Direct `char[]` (No Reverse)

Since we already know the exact length of the LCS from `dp[m][n]`, we can allocate a `char[] result = new char[dp[m][n]]` and fill it directly from right to left (`k = len - 1` down to `0`):

```java
public String printLCSDirectArray(String text1, String text2) {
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

    int len = dp[m][n];
    char[] lcs = new char[len];
    int index = len - 1;

    int i = m, j = n;
    while (i > 0 && j > 0) {
        if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
            lcs[index--] = text1.charAt(i - 1); // Placed at correct index immediately!
            i--;
            j--;
        } else if (dp[i - 1][j] > dp[i][j - 1]) {
            i--;
        } else {
            j--;
        }
    }

    return new String(lcs);
}
```
* Avoids allocating a `StringBuilder` and calling `sb.reverse()`.

---

## 6. Legendary Senior Interview Follow-Up: Hirschberg's Algorithm

An interviewer might ask:
> *"In Problem 01, we reduced space to O(min(m, n)). Here, to print the string, we used an O(m * n) table. Can we reconstruct the actual LCS string using only O(min(m, n)) space?"*

### The Answer:
Yes! Using **Hirschberg's Algorithm** (a Divide and Conquer strategy combined with forward and reverse LCS space-optimized arrays):
1. Split `text1` in half at `mid = m / 2`.
2. Compute the forward LCS row of `text1[0 .. mid]` with `text2`.
3. Compute the backward LCS row of `text1[mid .. m]` with `text2`.
4. The column `k` in `text2` that maximizes `forward[k] + backward[n - k]` is the exact split point where the optimal path crosses line `mid`!
5. Recursively solve for the top-left quadrant and bottom-right quadrant.
* **Time Complexity:** `O(m * n)` (sum of geometric halves: `m*n + m*n/2 + m*n/4 ... = 2 * m * n`).
* **Space Complexity:** **`O(min(m, n))`**!

Mentioning Hirschberg's Algorithm proves deep architectural and computational biology knowledge (it is the exact algorithm used in BLAST and DNA sequence alignment).

---

## 7. Comparison Table

| Approach | Time Complexity | Auxiliary Space | Key Advantage | When to Use |
|---|---|---|---|---|
| **1. User's Backtracking (`StringBuilder`)** | `O(m * n)` | `O(m * n)` | Clean, readable, standard interview solution | ⭐ **Primary recommendation in interviews** |
| **2. Direct `char[]` Array** | `O(m * n)` | `O(m * n)` | Zero string reverse overhead; direct memory writes | Production code performance |
| **3. Recursive DFS (All Distinct LCS)** | `O(m * n + 2^k)` | `O(m * n)` | Finds all multiple valid LCS strings | When problem asks for all permutations |
| **4. Hirschberg's Algorithm** | `O(m * n)` | `O(min(m, n))` | Optimal space string reconstruction | Senior/Staff interview follow-up |
