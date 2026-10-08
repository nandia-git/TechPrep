# Problem 11: Count Palindromic Subsequences of Length 5 (LeetCode 2484 - Hard)

---

## 1. Problem Statement & Rules

Given a string of digits `s`, return the number of **palindromic subsequences of `s` of length 5**.

Since the answer may be very large, return it **modulo `10^9 + 7`**.

A string is **palindromic** if it reads the same forward and backward.  
A **subsequence** is a string that can be derived from another string by deleting some or no characters without changing the order of the remaining characters.

### Constraints
- `1 <= s.length <= 10^4` (`10,000`)
- `s` consists of only digits (`'0'` through `'9'`).

### Examples

| Example | Input `s` | Output | Explanation |
|---|---|:---:|---|
| **Ex 1** | `"103301"` | **`2`** | 6 subsequences of length 5: `"10330"`, `"10331"`, `"10301"`, `"10301"`, `"13301"`, `"03301"`. Exactly two are `"10301"` (indices 0,1,2,4,5 and 0,1,3,4,5). |
| **Ex 2** | `"0000000"` | **`21`** | All subsequences are `"00000"`. Number of ways to choose 5 from 7 = `7! / (5! * 2!) = 21`. |
| **Ex 3** | `"9999900000"` | **`2`** | The only two palindromes of length 5 are `"99999"` and `"00000"`. |

---

## 2. The Interview Discovery Process: How to Spot the Pattern

In an interview, you do not want to guess or memorize. You want a structured mental framework to deduce the correct approach.

### 1. The Two Competing Palindrome Mental Models

Whenever you hear the word **Palindrome**, your brain naturally thinks of one of two classic models:

```text
Model A: Outside-In (Endpoints Matching)      Model B: Inside-Out (Center Pivot)
   [ a ] ... [ a ]                                 [ a ] [ b ] [ c ] [ b ] [ a ]
     │         │                                                 │
     └─────────┘                                               Center
Match s[left] == s[right] and recurse inward.          Fix center and expand outward.
(Classic Interval DP: LC 516, LC 730)                 (Classic Substring: LC 5, LC 647)
```

### 2. Why Model A (Interval DP) is Your Default Instinct, But Completely Fails Here

Most candidates instinctively attempt Interval DP (`left, right, len`) because standard palindrome problems use it. However, it fails here for **two fatal reasons**:

#### Reason 1: The Fixed-Length Mathematical Bug
In classic interval DP, palindromes can be *any length*. When you restrict length strictly to 5:
- Inclusion-exclusion formulas (`count(left+1, right) + count(left, right-1) - count(left+1, right-1)`) require rigorous window length guards.
- Missing `if (right - left + 1 < len) return 0;` causes the recursion to branch into windows of size 4, 3, 2, and 1, erroneously counting single characters as part of length 5.
- Subtraction in Java modulo arithmetic produces negative numbers without `(a - b + MOD) % MOD`.

#### Reason 2: The Constraint Massacre (The Ultimate Complexity Signal)
Look at the constraint: **`s.length <= 10,000` (`10^4`)**.
- An Interval DP state tuple `(left, right, len)` requires a table of `10,000 * 10,000 * 6` integers.
- Memory: `600,000,000 * 4 bytes = 2.4 Gigabytes`! It triggers an immediate `OutOfMemoryError`.
- Time: `10^4 * 10^4 = 10^8` operations, which triggers `Time Limit Exceeded (TLE)`.

> [!IMPORTANT]
> **The Golden Interview Complexity Rule:**  
> - If `n <= 500`, `O(n^2)` Interval DP is viable.  
> - If `n = 10,000`, any `O(n^2)` approach is **dead on arrival**.  
> - An input of `n = 10,000` **demands an O(n) or O(n log n) solution**! Interval DP must be rejected immediately.

### 3. Why Model B (Inside-Out / Center Pivot) is the Inevitable Choice

Why did the problem specify **fixed length 5**?  
Because **length 5 is an odd number with a single, unique center**!

Write down ANY length 5 palindrome:
`1 0 [3] 0 1`, `7 2 [9] 2 7`, `r a [d] a r`.

Look closely at the middle (3rd) character:
- Does the middle character have to match anything? **NO!**
- The middle character can literally be **ANY character in the string**.
- If we pick ANY character as the center `C` at index `k`:
  - The left side must contain two characters: `(A, B)`.
  - The right side must contain the mirror characters: `(B, A)`.
  - Form: **`A B [C] B A`**.

Look at the alphabet: **Digits `'0'` through `'9'`**.
- How many choices for `A`? 10 choices (`0` to `9`).
- How many choices for `B`? 10 choices (`0` to `9`).
- Total possible 2-digit patterns `(A, B)` = `10 * 10 = 100` pairs (`00`, `01`, ..., `99`).

Because 100 is a tiny constant, we don't have an exponential problem anymore. We have a simple counting problem!

---

## 3. Step-by-Step Optimization: From Brute Force to O(n)

Let's build the solution gradually, changing **one thing at a time**.

---

### Step 0: The Naive Brute Force (Choose 5 Indices)

To form a length 5 subsequence, pick 5 indices `i < j < k < l < r`:
- Check if `s[i] == s[r]` (outer match)
- Check if `s[j] == s[l]` (inner match)
- `s[k]` can be anything.

```java
// Time Complexity: O(n^5) - Completely impossible for n = 10,000
long count = 0;
for (int i = 0; i < n; i++) {
    for (int j = i + 1; j < n; j++) {
        for (int k = j + 1; k < n; k++) {
            for (int l = k + 1; l < n; l++) {
                for (int r = l + 1; r < n; r++) {
                    if (s.charAt(i) == s.charAt(r) && s.charAt(j) == s.charAt(l)) {
                        count++;
                    }
                }
            }
        }
    }
}
```
**Bottleneck:** 5 nested loops. `(10,000)^5 = 10^20` operations.

---

### Step 1: Decouple Left and Right by Fixing the Center Pivot `k`

Notice that the left pair `(i, j)` and the right pair `(l, r)` only interact through equality:
`s[i] == s[r]` and `s[j] == s[l]`.

Instead of looping all 5 indices together, **fix the center index `k` first**:
- `k` goes from `2` to `n - 3`.
- Left side has indices before `k`: `0 <= i < j < k`.
- Right side has indices after `k`: `k < l < r < n`.

```java
// Time Complexity: O(n^3) - Outer loop n, inner pairs n^2
for (int k = 2; k <= n - 3; k++) {
    // Check all pairs on left vs all pairs on right
    for (int i = 0; i < k; i++) {
        for (int j = i + 1; j < k; j++) {
            for (int l = k + 1; l < n; l++) {
                for (int r = l + 1; r < n; r++) {
                    if (s.charAt(i) == s.charAt(r) && s.charAt(j) == s.charAt(l)) {
                        count++;
                    }
                }
            }
        }
    }
}
```
**Improvement:** Decoupled into left and right.  
**Bottleneck:** Still `O(n^3)` because we re-scan pairs on the fly.

---

### Step 2: Aggregate by Values Instead of Indices (The 100-Pair Insight)

Ask yourself: **Do we care which specific indices formed `(i, j)`?**  
**NO!** We only care about the *characters* they hold.

Suppose on the left of `k`, the subsequence `"1 0"` appears 3 times.  
Suppose on the right of `k`, the mirror subsequence `"0 1"` appears 4 times.  
How many `"1 0 [s[k]] 0 1"` palindromes are formed?  
`3 * 4 = 12` palindromes! (Multiplication rule of combinatorics).

Because digits are only `'0'` through `'9'`, there are only **100 possible pairs**:
`00, 01, 02, ..., 99`.

Here is the complete working code for Step 2, including the `countPairs` helper:

```java
// Time Complexity: O(n^2) - For each center k, countPairs scans in O(n)
public static int countPalindromesStep2(String s) {
    int n = s.length();
    int MOD = 1_000_000_007;
    long total = 0;

    for (int k = 2; k <= n - 3; k++) {
        // Count all 100 pairs on the left and all 100 pairs on the right
        int[][] leftPairs = countPairs(s.substring(0, k));
        int[][] rightPairs = countPairs(s.substring(k + 1));

        // Multiply matching mirror pairs: left (a, b) with right (b, a)
        for (int a = 0; a < 10; a++) {
            for (int b = 0; b < 10; b++) {
                long ways = (1L * leftPairs[a][b] * rightPairs[b][a]) % MOD;
                total = (total + ways) % MOD;
            }
        }
    }
    return (int) total;
}

/**
 * Counts the frequency of all 100 digit pairs (A, B) appearing as subsequences in `sub`.
 * Time Complexity: O(sub.length() * 10) = O(len)
 */
private static int[][] countPairs(String sub) {
    int[][] pairs = new int[10][10];
    int[] singleCount = new int[10];

    for (int i = 0; i < sub.length(); i++) {
        int d = sub.charAt(i) - '0';
        
        // Key Insight: Current digit d forms a pair (prevD, d) with
        // EVERY instance of prevD that appeared before it in this substring!
        for (int prevD = 0; prevD < 10; prevD++) {
            pairs[prevD][d] = (pairs[prevD][d] + singleCount[prevD]) % 1_000_000_007;
        }
        
        singleCount[d]++; // Record this digit for future pairs
    }

    return pairs;
}
```

**Why `countPairs` works in `O(len)`:**  
Whenever we see digit `d`, we don't need a nested loop over past indices. We already know how many times each digit `prevD` appeared before `d` (stored in `singleCount[prevD]`). So in `O(10)` operations, we form all new pairs ending with `d`!

**Improvement:** Inner work per center dropped to 100 multiplications.  
**Bottleneck:** `countPairs` still re-scans the string for every center `k`, taking `O(n * n) = O(n^2)` time. For `n = 10,000`, `10^8` operations is still borderline too slow for a 50 ms SLA.

---

### Step 3: Eliminate Re-Scanning with Prefix and Suffix Tables (O(n) Time)

Why re-scan the right side for every center `k`?  
The right side is just the suffix `s[k + 1 ... n - 1]`. We can **precompute** it in a single backward pass!

#### How to count 2-digit pairs in a single pass:
Think about how you count pairs like `"1 0"` as you read a string:
Suppose you have string `"1 ... 1 ... 0"`.
- When you see `'0'`, how many `"1 0"` pairs did it just create?
- It pairs with **every `'1'` that appeared before it**!
- If you have seen two `'1'`s so far, seeing a `'0'` creates **2 new `"1 0"` pairs**.

So:
```text
pairCount[A][B] += singleCount[A]
```

#### Precompute Suffix Pairs Backwards:
Scan backwards from `n - 1` down to `0`.  
`suffixPairs[i][A][B]` stores the count of subsequence `"A B"` in `s[i ... n - 1]`.

```java
int[][][] suffixPairs = new int[n][10][10];
int[] sufSingleCount = new int[10];

for (int i = n - 1; i >= 0; i--) {
    int d = s.charAt(i) - '0';
    if (i < n - 1) {
        // Copy counts from i + 1
        for (int a = 0; a < 10; a++) {
            System.arraycopy(suffixPairs[i + 1][a], 0, suffixPairs[i][a], 0, 10);
        }
    }
    // Digit d forms pair (d, nextD) with all digits that appeared to its right
    for (int nextD = 0; nextD < 10; nextD++) {
        suffixPairs[i][d][nextD] = (suffixPairs[i][d][nextD] + sufSingleCount[nextD]) % MOD;
    }
    sufSingleCount[d]++;
}
```

Now, finding right-side pairs for any center `k` takes **`O(1)`** time: just read `suffixPairs[k + 1]`!

---

### Step 4: Rolling Prefix Sweep (Space Optimization to O(100) Aux Space)

Do we need a 3D table for the left side?  
**NO!** We can maintain the left prefix pairs **on the fly** in a single `10x10` array as we sweep `i` from left to right:

```java
int[] prefSingleCount = new int[10];
int[][] prefPairs = new int[10][10]; // Only 100 ints of memory!

for (int i = 0; i < n; i++) {
    int d = s.charAt(i) - '0';

    // 1. If i can be a center pivot (2 <= i <= n - 3), calculate palindromes!
    if (i >= 2 && i <= n - 3) {
        for (int a = 0; a < 10; a++) {
            for (int b = 0; b < 10; b++) {
                long ways = (1L * prefPairs[a][b] * suffixPairs[i + 1][b][a]) % MOD;
                totalPalindromes = (totalPalindromes + ways) % MOD;
            }
        }
    }

    // 2. Incorporate s[i] into prefix pairs for FUTURE centers
    for (int prevD = 0; prevD < 10; prevD++) {
        prefPairs[prevD][d] = (prefPairs[prevD][d] + prefSingleCount[prevD]) % MOD;
    }
    prefSingleCount[d]++;
}
```

---

## 4. Complete Canonical Java Solution

```java
public class Solution {
    private static final int MOD = 1_000_000_007;

    public int countPalindromes(String s) {
        int n = s.length();
        if (n < 5) return 0;

        // suffixPairs[i][a][b] = count of subsequence "a b" in s[i ... n - 1]
        // Memory: 10,000 * 10 * 10 * 4 bytes = ~4 MB
        int[][][] suffixPairs = new int[n][10][10];
        int[] sufCount = new int[10];

        // Step 1: Precompute suffix 2-digit pairs backwards
        for (int i = n - 1; i >= 0; i--) {
            int d = s.charAt(i) - '0';
            if (i < n - 1) {
                for (int a = 0; a < 10; a++) {
                    System.arraycopy(suffixPairs[i + 1][a], 0, suffixPairs[i][a], 0, 10);
                }
            }
            for (int nextD = 0; nextD < 10; nextD++) {
                suffixPairs[i][d][nextD] = (suffixPairs[i][d][nextD] + sufCount[nextD]) % MOD;
            }
            sufCount[d]++;
        }

        int[] prefCount = new int[10];
        int[][] prefPairs = new int[10][10]; // Rolling left pairs
        long totalPalindromes = 0;

        // Step 2: Forward sweep over all possible center pivots k (2 <= k <= n - 3)
        for (int i = 0; i < n; i++) {
            int d = s.charAt(i) - '0';

            // Center pivot evaluation
            if (i >= 2 && i <= n - 3) {
                for (int a = 0; a < 10; a++) {
                    for (int b = 0; b < 10; b++) {
                        if (prefPairs[a][b] > 0 && suffixPairs[i + 1][b][a] > 0) {
                            long ways = (1L * prefPairs[a][b] * suffixPairs[i + 1][b][a]) % MOD;
                            totalPalindromes = (totalPalindromes + ways) % MOD;
                        }
                    }
                }
            }

            // Update rolling prefix pairs after evaluating index i as a center
            for (int prevD = 0; prevD < 10; prevD++) {
                prefPairs[prevD][d] = (prefPairs[prevD][d] + prefCount[prevD]) % MOD;
            }
            prefCount[d]++;
        }

        return (int) totalPalindromes;
    }
}
```

### Complexity Breakdown
- **Time Complexity:** `O(100 * n) = O(n)` operations. For `n = 10,000`, this takes ~1,100,000 simple operations and runs in **~4 milliseconds**.
- **Space Complexity:** `O(100 * n)` for `suffixPairs` table (~4 MB of RAM, well within 256 MB limits). Rolling prefix only uses a `10x10` array (`O(1)` auxiliary space).

---

## 5. Visual Trace Walkthrough (`s = "103301"`)

```text
String: s = "1 0 3 3 0 1" (n = 6)
Indices:    0 1 2 3 4 5

Valid Center Pivots (need >= 2 chars left and >= 2 chars right):
Only k = 2 (s[2] = '3') and k = 3 (s[3] = '3')

----------------------------------------------------------------------------
Center Pivot k = 2 ('3'):
- Left Substring s[0 ... 1] = "10"
  Prefix pairs in "10": only pair (1, 0) with count 1
- Right Substring s[3 ... 5] = "301"
  Suffix pairs in "301": (3, 0), (3, 1), and (0, 1) each with count 1
- Required Match:
  Left pair (1, 0) requires Right pair (0, 1) to form palindrome "1 0 3 0 1"
  Ways = prefPairs[1][0] * suffixPairs[3][0][1] = 1 * 1 = 1 palindrome!

----------------------------------------------------------------------------
Center Pivot k = 3 ('3'):
- Left Substring s[0 ... 2] = "103"
  Prefix pairs: (1, 0)=1, (1, 3)=1, (0, 3)=1
- Right Substring s[4 ... 5] = "01"
  Suffix pairs: only (0, 1) with count 1
- Required Match:
  Left pair (1, 0) requires Right pair (0, 1) to form palindrome "1 0 3 0 1"
  Ways = prefPairs[1][0] * suffixPairs[4][0][1] = 1 * 1 = 1 palindrome!

----------------------------------------------------------------------------
Total Palindromes = 1 + 1 = 2 (Matches Example 1!)
```

---

## 6. Optimization Evolution Comparison Table

| Step | Technique | Time Complexity | Auxiliary Space | Bottleneck Removed |
|---|---|---|---|---|
| **Step 0** | 5 Nested Loops | `O(n^5)` | `O(1)` | Baseline Brute Force |
| **Step 1** | Decouple Left & Right (Center Pivot) | `O(n^3)` | `O(1)` | Removed outer-inner loop entanglement |
| **Step 2** | Aggregate by 100 Digit Pairs | `O(n^2)` | `O(100)` | Replaced index checks with value frequency multiplication |
| **Step 3** | Precompute Suffix Table | `O(100 * n) = O(n)` | `O(100 * n)` (~4 MB) | Eliminated repeated suffix re-scanning |
| **Step 4** | Rolling Prefix Array | `O(100 * n) = O(n)` | `O(100 * n)` (Only 1 table) | Dropped prefix table to a flat `10x10` array |

---

## 7. The "Interview Cheat-Code": How to Recall This Naturally

Whenever you encounter a problem that asks to:  
*"Count palindromic subsequences of fixed length K (e.g. 5 or 3)"*

Follow this 3-step mental trigger:
1. **Spot the Odd Length Symmetry:**  
   `_ _ [CENTER] _ _`. The center is completely unrestricted.
2. **Inside-Out Pivot:**  
   Loop over each valid center index `k`.
3. **Finite Alphabet Frequency Multiplication:**  
   Left needs `(A, B)`, right needs `(B, A)`.  
   Multiply `leftPairs[A][B] * rightPairs[B][A]` across all alphabet pairs.
