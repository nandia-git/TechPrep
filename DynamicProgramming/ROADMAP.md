# Dynamic Programming Mastery Curriculum & Progress Tracker

> **Core Philosophy:** Dynamic Programming is not memorizing 200 state transitions. Mastery is recognizing the underlying subproblem DAG within 5 minutes:
> **What is the state tuple? What are the choices from this state? What is the recurrence relation? What are the base cases? Can we optimize space by dropping dimensions?**

---

## The 4 Universal DP Transitions

### 1. 1D Linear Recurrence (Fibonacci / Choice of Previous k)
```text
dp[i] = combine(dp[i - 1], dp[i - 2], ..., dp[i - k])
```

### 2. 0/1 Knapsack & Unbounded Knapsack
```text
dp[i][w] = max(dp[i - 1][w], val[i] + dp[i - 1][w - wt[i]])
```

### 3. Longest Common Subsequence / Edit Distance (2-Sequence Alignment)
```
dp[i][j] = 1 + dp[i - 1][j - 1]              if s1[i] == s2[j]
           max(dp[i - 1][j], dp[i][j - 1])   otherwise
```

### 4. Interval DP (Split Point Optimization)
```text
dp[i][j] = min_(i <= k < j) (dp[i][k] + dp[k + 1][j] + cost(i, j, k))
```

---

## Curriculum & Progress Tracker

### Phase 1: 1D Dynamic Programming & Linear Recurrences
*Target: Master state transitions, memoization, tabulation, and rolling variable space optimization.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 01 | 70 | Climbing Stairs | `Pattern01_1D_DP` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_ClimbingStairs](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem01_ClimbingStairs) |
| 02 | — | Frog Jump (GfG / AtCoder Frog 1) | `Pattern01_1D_DP` | Easy/Med | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_FrogJump](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem02_FrogJump) |
| 03 | — | Frog Jump with K Jumps (GfG / AtCoder Frog 2) | `Pattern01_1D_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_FrogJumpWithKJumps](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem03_FrogJumpWithKJumps) |
| 04 | 746 | Min Cost Climbing Stairs | `Pattern01_1D_DP` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_MinCostClimbingStairs](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem04_MinCostClimbingStairs) |
| 05 | 198 | House Robber | `Pattern01_1D_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_HouseRobber](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem05_HouseRobber) |
| 06 | 213 | House Robber II (Circular) | `Pattern01_1D_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_HouseRobberII](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem06_HouseRobberII) |
| 07 | 91 | Decode Ways | `Pattern01_1D_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem07_DecodeWays](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem07_DecodeWays) |
| 08 | 139 | Word Break | `Pattern01_1D_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem08_WordBreak](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem08_WordBreak) |
| 09 | 300 | Longest Increasing Subsequence (LIS) | `Pattern01_1D_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem09_LongestIncreasingSubsequence](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem09_LongestIncreasingSubsequence) |
| 10 | 322 | Coin Change (Fewest Coins) | `Pattern01_1D_DP` | Medium | ⬜ | `----` | |
| 11 | 518 | Coin Change II (Total Ways) | `Pattern01_1D_DP` | Medium | ⬜ | `----` | |
| 12 | 152 | Maximum Product Subarray | `Pattern01_1D_DP` | Medium | ⬜ | `----` | |

---

### Phase 2: 2D Grid DP & Multi-Choice State Transitions
*Target: Master multi-dimensional state tuples, matrix paths, obstacle handling, and row-wise rolling space optimization.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 01 | — | Ninja's Training (AtCoder Vacation / LC 256) | `Pattern02_2D_Grid_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_NinjasTraining](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem01_NinjasTraining) |
| 02 | 62 | Unique Paths | `Pattern02_2D_Grid_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_UniquePaths](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem02_UniquePaths) |
| 03 | 63 | Unique Paths II (Maze with Obstacles) | `Pattern02_2D_Grid_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_UniquePathsII](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem03_UniquePathsII) |
| 04 | 64 | Minimum Path Sum | `Pattern02_2D_Grid_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_MinimumPathSum](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem04_MinimumPathSum) |
| 05 | 120 | Triangle (Fixed-Start Variable-End) | `Pattern02_2D_Grid_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_Triangle](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem05_Triangle) |
| 06 | 931 | Minimum Falling Path Sum | `Pattern02_2D_Grid_DP` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_MinimumFallingPathSum](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem06_MinimumFallingPathSum) |
| 07 | 1463 | Cherry Pickup II (Simultaneous Traversal / 3D Grid DP) | `Pattern02_2D_Grid_DP` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem07_CherryPickupII](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem07_CherryPickupII) |

---

### Phase 3: 0/1 & Unbounded Knapsack Variants
*Target: Master pick vs. non-pick transitions, bounded vs. unbounded item reuse, and right-to-left 1D array space optimization.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 01 | — | Subset Sum Equal to Target (DP-14) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_SubsetSumEqualToTarget](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem01_SubsetSumEqualToTarget) |
| 02 | 416 | Partition Equal Subset Sum | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_PartitionEqualSubsetSum](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem02_PartitionEqualSubsetSum) |
| 03 | — | Partition Set Into Two Subsets With Minimum Absolute Difference (DP-16) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_PartitionSetWithMinimumDifference](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem03_PartitionSetWithMinimumDifference) |
| 04 | — | Count Subsets with Sum K (DP-17) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_CountSubsetsWithSumK](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem04_CountSubsetsWithSumK) |
| 05 | — | Count Partitions with Given Difference (DP-18) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_CountPartitionsWithGivenDifference](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem05_CountPartitionsWithGivenDifference) |
| 06 | — | 0/1 Knapsack Problem (DP-19) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_Knapsack01](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem06_Knapsack01) |
| 07 | 494 | Target Sum | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem07_TargetSum](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem07_TargetSum) |
| 08 | 322 | Coin Change (Fewest Coins) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem08_CoinChange](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem08_CoinChange) |
| 09 | 518 | Coin Change II (Total Ways) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D⚠️ C⚠️ E✅` | [Problem09_CoinChangeII](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem09_CoinChangeII) |
| 10 | — | Unbounded Knapsack (DP-23) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D⚠️ C⚠️ E✅` | [Problem10_UnboundedKnapsack](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem10_UnboundedKnapsack) |
| 11 | — | Rod Cutting Problem (DP-24) | `Pattern03_Knapsack_Subsets` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem11_RodCutting](file:///c:/Study/DSA/DynamicProgramming/Pattern03_Knapsack_Subsets/Problem11_RodCutting) |

---

### Phase 4: Dynamic Programming on Strings (Subsequences, LCS & String Alignment)
*Target: Master 2-sequence alignment, pick vs. non-pick subsequence decisions, 2D string matrices, and space optimization.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 00 | 78 | Subsets / Subsequence Generation (Prerequisite) | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem00_Subsets](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem00_Subsets) |
| 01 | 1143 | Longest Common Subsequence (LCS) | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_LongestCommonSubsequence](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem01_LongestCommonSubsequence) |
| 02 | — | Print Longest Common Subsequence | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_PrintLongestCommonSubsequence](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem02_PrintLongestCommonSubsequence) |
| 03 | — | Longest Common Substring | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_LongestCommonSubstring](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem03_LongestCommonSubstring) |
| 04 | 516 | Longest Palindromic Subsequence | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_LongestPalindromicSubsequence](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem04_LongestPalindromicSubsequence) |
| 05 | 1312 | Minimum Insertion Steps to Make a String Palindrome | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_MinimumInsertionStepsToMakeAStringPalindrome](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem05_MinimumInsertionStepsToMakeAStringPalindrome) |
| 06 | 583 | Delete Operation for Two Strings | `Pattern04_DP_on_Strings` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_DeleteOperationForTwoStrings](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem06_DeleteOperationForTwoStrings) |
| 07 | 1092 | Shortest Common Supersequence | `Pattern04_DP_on_Strings` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem07_ShortestCommonSupersequence](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem07_ShortestCommonSupersequence) |
| 08 | 115 | Distinct Subsequences | `Pattern04_DP_on_Strings` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem08_DistinctSubsequences](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem08_DistinctSubsequences) |
| 09 | 72 | Edit Distance | `Pattern04_DP_on_Strings` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem09_EditDistance](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem09_EditDistance) |
| 10 | 44 | Wildcard Matching | `Pattern04_DP_on_Strings` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem10_WildcardMatching](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem10_WildcardMatching) |
| 11 | 2484 | Count Palindromic Subsequences (Length 5) | `Pattern04_DP_on_Strings` | Hard | 🟢 Solved | `R✅ D⚠️ C⚠️ E✅` | [Problem11_CountPalindromicSubsequences](file:///c:/Study/DSA/DynamicProgramming/Pattern04_DP_on_Strings/Problem11_CountPalindromicSubsequences) |

---

### Phase 5: Dynamic Programming on Stocks (State Machine & Multi-Transaction Decisions)
*Target: Master decision state tuples (day, buy/sell hold state, transaction cap k, cooldown), state machine transitions, and rolling variable space optimization.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 01 | 121 | Best Time to Buy and Sell Stock (Single Transaction) | `Pattern05_DP_on_Stocks` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_BestTimeToBuyAndSellStock](file:///c:/Study/DSA/DynamicProgramming/Pattern05_DP_on_Stocks/Problem01_BestTimeToBuyAndSellStock) |
| 02 | 122 | Best Time to Buy and Sell Stock II (Infinite Transactions) | `Pattern05_DP_on_Stocks` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_BestTimeToBuyAndSellStockII](file:///c:/Study/DSA/DynamicProgramming/Pattern05_DP_on_Stocks/Problem02_BestTimeToBuyAndSellStockII) |
| 03 | 123 | Best Time to Buy and Sell Stock III (At Most 2 Transactions) | `Pattern05_DP_on_Stocks` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_BestTimeToBuyAndSellStockIII](file:///c:/Study/DSA/DynamicProgramming/Pattern05_DP_on_Stocks/Problem03_BestTimeToBuyAndSellStockIII) |
| 04 | 188 | Best Time to Buy and Sell Stock IV (At Most K Transactions) | `Pattern05_DP_on_Stocks` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_BestTimeToBuyAndSellStockIV](file:///c:/Study/DSA/DynamicProgramming/Pattern05_DP_on_Stocks/Problem04_BestTimeToBuyAndSellStockIV) |
| 05 | 309 | Best Time to Buy and Sell Stock with Cooldown | `Pattern05_DP_on_Stocks` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_BestTimeToBuyAndSellStockWithCooldown](file:///c:/Study/DSA/DynamicProgramming/Pattern05_DP_on_Stocks/Problem05_BestTimeToBuyAndSellStockWithCooldown) |
| 06 | 714 | Best Time to Buy and Sell Stock with Transaction Fee | `Pattern05_DP_on_Stocks` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_BestTimeToBuyAndSellStockWithTransactionFee](file:///c:/Study/DSA/DynamicProgramming/Pattern05_DP_on_Stocks/Problem06_BestTimeToBuyAndSellStockWithTransactionFee) |

---

## Pattern Mastery Checkpoints

| Pattern | Phase | Mastery Condition | Verified Date |
|---|---|---|---|
| **1D Linear DP** | Phase 1 | Can write top-down, bottom-up, and space-optimized O(1) without hesitation. | 🟡 In Progress (9/12) |
| **2D Grid DP** | Phase 2 | Can navigate grid boundaries, multi-choice constraints, and space-optimize to 1 row/variables. | 🟢 Completed (7/7) |
| **Knapsack Variants** | Phase 3 | Identifies 0/1 vs unbounded knapsack and direction of inner loop iteration. | 🟢 Completed (11/11) |
| **LCS & String DP** | Phase 4 | Can derive 2D table transitions and reconstruct optimal path. | 🟢 Completed (12/12) |
| **DP on Stocks** | Phase 5 | Master state machine (hold/free), transaction caps, cooldowns, and O(1) space. | 🟢 Completed (6/6) |
| **Interval DP** | Phase 6 | Can order loops by interval length and find split point k. | ⬜ |
