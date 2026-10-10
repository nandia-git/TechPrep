import java.util.*;

/**
 * ============================================================================
 * Problem 08: Word Break (LeetCode 139 - Medium)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence & Partitioning
 * ============================================================================
 *
 * Problem Statement:
 * Given a string s and a dictionary of strings wordDict, return true if s can
 * be segmented into a space-separated sequence of one or more dictionary words.
 *
 * Note that the same word in the dictionary may be reused multiple times.
 *
 * Implementations included:
 * 1. wordBreakUser: User's Backward Tabulation (O(n * m * L) Time, O(n) Space)
 * 2. wordBreakTabulationBackward: Canonical Backward DP with HashSet (O(n * L^2) Time, O(n + dict) Space)
 * 3. wordBreakTabulationForward: Canonical Forward Prefix DP (O(n * L^2) Time, O(n + dict) Space)
 * 4. wordBreakMemoization: Top-Down Recursion with Memoization (O(n * m * L) Time, O(n) Space)
 * 5. wordBreakRecursion: Pure Recursion (O(m^n) Time, O(n) Stack Space) - Demonstration
 * 6. wordBreakTrie: Trie-Optimized DP (O(n * L) Time, O(totalDictChars + n) Space) - Zero substring allocations
 * 7. wordBreakBitmask: Rolling Bitmask Space-Optimized (O(n * m * L) Time, O(1) Aux Space when L <= 62)
 * 8. wordBreakWithTrace: Step-by-step visual decision tracer for interview demonstration
 * ============================================================================
 */
public class WordBreak {

    // -------------------------------------------------------------------------
    // Approach 1: User's Submitted Backward Tabulation
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n * m * L) where n = s.length(), m = wordDict.size(), L = avg word len
    // Space Complexity: O(n) for dp table
    public static boolean wordBreakUser(String s, List<String> wordDict) {
        int sLen = s.length();
        boolean[] dp = new boolean[s.length() + 1];
        dp[s.length()] = true;
        for (int i = s.length() - 1; i >= 0; i--) {
            for (String word : wordDict) {
                int len = word.length();
                if (i + len <= sLen && s.substring(i, i + len).equals(word)) {
                    dp[i] = dp[i + len];
                    if (dp[i]) break; // Early prune when a valid word is found
                }
            }
        }
        return dp[0];
    }

    // -------------------------------------------------------------------------
    // Approach 2: Backward Tabulation with HashSet & Max-Length Bound
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n * L^2) where L = max word length in dictionary
    // Space Complexity: O(n + dict) for dp table + HashSet
    // Advantage: If wordDict has 10,000 words but max length is 20, we do at most
    // 20 substring checks per index i instead of 10,000!
    public static boolean wordBreakTabulationBackward(String s, List<String> wordDict) {
        int n = s.length();
        Set<String> dict = new HashSet<>(wordDict);
        int maxLen = 0;
        for (String w : wordDict) {
            maxLen = Math.max(maxLen, w.length());
        }

        boolean[] dp = new boolean[n + 1];
        dp[n] = true;

        for (int i = n - 1; i >= 0; i--) {
            int endLimit = Math.min(n, i + maxLen);
            for (int j = i + 1; j <= endLimit; j++) {
                if (dp[j] && dict.contains(s.substring(i, j))) {
                    dp[i] = true;
                    break;
                }
            }
        }

        return dp[0];
    }

    // -------------------------------------------------------------------------
    // Approach 3: Canonical Forward Prefix DP
    // -------------------------------------------------------------------------
    // dp[i] = true if prefix s[0 ... i - 1] can be segmented
    // Time Complexity:  O(n * L^2)
    // Space Complexity: O(n + dict)
    public static boolean wordBreakTabulationForward(String s, List<String> wordDict) {
        int n = s.length();
        Set<String> dict = new HashSet<>(wordDict);
        int maxLen = 0;
        for (String w : wordDict) {
            maxLen = Math.max(maxLen, w.length());
        }

        boolean[] dp = new boolean[n + 1];
        dp[0] = true;

        for (int i = 1; i <= n; i++) {
            int startLimit = Math.max(0, i - maxLen);
            for (int j = i - 1; j >= startLimit; j--) {
                if (dp[j] && dict.contains(s.substring(j, i))) {
                    dp[i] = true;
                    break;
                }
            }
        }

        return dp[n];
    }

    // -------------------------------------------------------------------------
    // Approach 4: Top-Down Recursion with Memoization
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n * m * L)
    // Space Complexity: O(n) for memo table + recursion stack
    public static boolean wordBreakMemoization(String s, List<String> wordDict) {
        return dfsMemo(0, s, wordDict, new Boolean[s.length() + 1]);
    }

    private static boolean dfsMemo(int i, String s, List<String> wordDict, Boolean[] memo) {
        if (i == s.length()) return true;
        if (memo[i] != null) return memo[i];

        for (String word : wordDict) {
            int len = word.length();
            if (i + len <= s.length() && s.startsWith(word, i)) {
                if (dfsMemo(i + len, s, wordDict, memo)) {
                    return memo[i] = true;
                }
            }
        }
        return memo[i] = false;
    }

    // -------------------------------------------------------------------------
    // Approach 5: Pure Recursion (Demonstration of Exponential State Tree)
    // -------------------------------------------------------------------------
    // Time Complexity:  O(m^n)
    // Space Complexity: O(n) recursion stack
    public static boolean wordBreakRecursion(String s, List<String> wordDict) {
        return dfsRecursive(0, s, wordDict);
    }

    private static boolean dfsRecursive(int i, String s, List<String> wordDict) {
        if (i == s.length()) return true;

        for (String word : wordDict) {
            int len = word.length();
            if (i + len <= s.length() && s.startsWith(word, i)) {
                if (dfsRecursive(i + len, s, wordDict)) {
                    return true;
                }
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Approach 6: Trie-Optimized DP (Staff / SDE-3 Production Solution)
    // -------------------------------------------------------------------------
    // Eliminates all s.substring() object creation and hash-collision overhead.
    // Instead of allocating substrings, we walk the Trie character by character.
    // Time Complexity:  O(n * L)
    // Space Complexity: O(totalDictChars + n)
    static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isWord = false;
    }

    public static boolean wordBreakTrie(String s, List<String> wordDict) {
        TrieNode root = new TrieNode();
        for (String word : wordDict) {
            TrieNode curr = root;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (curr.children[c] == null) {
                    curr.children[c] = new TrieNode();
                }
                curr = curr.children[c];
            }
            curr.isWord = true;
        }

        int n = s.length();
        boolean[] dp = new boolean[n + 1];
        dp[n] = true;

        for (int i = n - 1; i >= 0; i--) {
            TrieNode curr = root;
            for (int j = i; j < n; j++) {
                int c = s.charAt(j) - 'a';
                if (curr.children[c] == null) {
                    break; // No dictionary word matches this prefix branch
                }
                curr = curr.children[c];
                if (curr.isWord && dp[j + 1]) {
                    dp[i] = true;
                    break;
                }
            }
        }

        return dp[0];
    }

    // -------------------------------------------------------------------------
    // Approach 7: Rolling Bitmask Space-Optimized (O(1) Auxiliary Space)
    // -------------------------------------------------------------------------
    // Constraints state maxWordLen <= 20 (well within a 64-bit integer!).
    // State dp[i] depends only on states in window [i + 1 ... i + maxWordLen].
    // Bit k of `mask` represents dp[i + k].
    // Shift mask left at each step backwards. Bit 0 represents dp[i].
    // Time Complexity:  O(n * m * L)
    // Space Complexity: O(1) Auxiliary Space (a single 64-bit long integer!)
    public static boolean wordBreakBitmask(String s, List<String> wordDict) {
        int n = s.length();
        int maxLen = 0;
        for (String w : wordDict) {
            maxLen = Math.max(maxLen, w.length());
        }

        // Fallback to circular boolean buffer if maxLen >= 62
        if (maxLen >= 62) {
            boolean[] circular = new boolean[maxLen + 1];
            circular[n % (maxLen + 1)] = true;
            for (int i = n - 1; i >= 0; i--) {
                circular[i % (maxLen + 1)] = false;
                for (String word : wordDict) {
                    int len = word.length();
                    if (i + len <= n && s.startsWith(word, i)) {
                        if (circular[(i + len) % (maxLen + 1)]) {
                            circular[i % (maxLen + 1)] = true;
                            break;
                        }
                    }
                }
            }
            return circular[0];
        }

        // Single 64-bit CPU register holds the entire DP sliding window!
        // At i = n: dp[n] = true => bit 0 is 1.
        long mask = 1L;

        for (int i = n - 1; i >= 0; i--) {
            mask = mask << 1; // Shift window: what was at i+k is now at distance k+1
            boolean valid = false;

            for (String word : wordDict) {
                int len = word.length();
                if (i + len <= n && s.startsWith(word, i)) {
                    // Check if dp[i + len] is true: bit len of mask
                    if ((mask & (1L << len)) != 0) {
                        valid = true;
                        break;
                    }
                }
            }

            if (valid) {
                mask |= 1L; // Set bit 0 (dp[i] = true)
            }
        }

        return (mask & 1L) != 0;
    }

    // -------------------------------------------------------------------------
    // Approach 8: Follow-Up 2 Architecture (10,000,000 Words Scale)
    // -------------------------------------------------------------------------
    // Demonstrates:
    // 1. Inversion of control: Only query candidates generated by `s` (<= 6,000)
    // 2. In-Memory Bloom Filter for zero-IO CPU-speed pruning
    // 3. Disk-Backed / Remote Storage with query cache
    public static class BloomFilter {
        private final BitSet bitset;
        private final int bitSize;
        private final int numHashes;

        public BloomFilter(int expectedElements, double falsePositiveRate) {
            this.bitSize = (int) Math.ceil(-expectedElements * Math.log(falsePositiveRate) / (Math.log(2) * Math.log(2)));
            this.numHashes = (int) Math.round(((double) bitSize / expectedElements) * Math.log(2));
            this.bitset = new BitSet(bitSize);
        }

        public void add(String s) {
            for (int seed : getHashSeeds()) {
                int hash = hash(s, seed);
                bitset.set(Math.abs(hash % bitSize));
            }
        }

        public boolean mightContain(String s) {
            for (int seed : getHashSeeds()) {
                int hash = hash(s, seed);
                if (!bitset.get(Math.abs(hash % bitSize))) {
                    return false; // Zero false negatives
                }
            }
            return true;
        }

        private int[] getHashSeeds() {
            return new int[]{17, 31, 67, 127, 257, 509, 1021};
        }

        private int hash(String s, int seed) {
            int h = seed;
            for (int i = 0; i < s.length(); i++) {
                h = 31 * h + s.charAt(i);
            }
            return h;
        }
    }

    public static class ExternalDictionaryStore {
        private final Set<String> storage = new HashSet<>();
        private int diskLookups = 0;

        public void insert(String word) {
            storage.add(word);
        }

        public boolean containsExact(String word) {
            diskLookups++;
            return storage.contains(word);
        }

        public int getDiskLookups() {
            return diskLookups;
        }

        public void resetCounter() {
            diskLookups = 0;
        }
    }

    public static boolean wordBreakLargeScale(String s, BloomFilter bloomFilter, ExternalDictionaryStore externalStore, int maxWordLen) {
        int n = s.length();
        boolean[] dp = new boolean[n + 1];
        dp[n] = true;

        Map<String, Boolean> queryCache = new HashMap<>();

        for (int i = n - 1; i >= 0; i--) {
            int endLimit = Math.min(n, i + maxWordLen);
            for (int j = i + 1; j <= endLimit; j++) {
                if (!dp[j]) continue;

                String candidate = s.substring(i, j);

                // Tier 1: Bloom filter rejection
                if (!bloomFilter.mightContain(candidate)) {
                    continue; // 0 Disk IO: guaranteed not in dictionary
                }

                // Tier 2: Check query cache or external disk store
                boolean exists = queryCache.computeIfAbsent(candidate, externalStore::containsExact);
                if (exists) {
                    dp[i] = true;
                    break;
                }
            }
        }

        return dp[0];
    }

    // -------------------------------------------------------------------------
    // Visual Step-by-Step Decision Tracer
    // -------------------------------------------------------------------------
    public static void wordBreakWithTrace(String s, List<String> wordDict) {
        System.out.println("============================================================================");
        System.out.printf("Visual Execution Trace for: s = \"%s\", dict = %s%n", s, wordDict);
        System.out.println("============================================================================");

        int n = s.length();
        boolean[] dp = new boolean[n + 1];
        dp[n] = true;
        System.out.printf("[Base Case] dp[%d] = true (empty suffix \"%s\")%n", n, "");

        for (int i = n - 1; i >= 0; i--) {
            System.out.printf("[Index %2d] Examining suffix \"%s\":%n", i, s.substring(i));
            boolean matched = false;

            for (String word : wordDict) {
                int len = word.length();
                if (i + len <= n && s.substring(i, i + len).equals(word)) {
                    boolean nextState = dp[i + len];
                    System.out.printf("   -> Matches word \"%s\" (len %d) -> Suffix remaining: \"%s\" (dp[%d] = %s)%n",
                            word, len, s.substring(i + len), (i + len), nextState);
                    if (nextState) {
                        dp[i] = true;
                        matched = true;
                        System.out.printf("   ==> SUCCESS: dp[%d] = true (Segmentable via \"%s\")%n", i, word);
                        break;
                    }
                }
            }

            if (!matched) {
                System.out.printf("   ==> FAIL: dp[%d] = false (No valid word continuation)%n", i);
            }
        }

        System.out.printf("Final Result: dp[0] = %s%n%n", dp[0]);
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    static class TestCase {
        String name;
        String s;
        List<String> wordDict;
        boolean expected;
        boolean skipRecursion;

        TestCase(String name, String s, List<String> wordDict, boolean expected, boolean skipRecursion) {
            this.name = name;
            this.s = s;
            this.wordDict = wordDict;
            this.expected = expected;
            this.skipRecursion = skipRecursion;
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 08: Word Break (LeetCode 139 - Medium)");
        System.out.println(" Verification Test Suite across All Paradigms");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1
            new TestCase("LC Ex 1: leetcode", "leetcode", Arrays.asList("leet", "code"), true, false),

            // 2. LeetCode Example 2: Reusable words
            new TestCase("LC Ex 2: applepenapple", "applepenapple", Arrays.asList("apple", "pen"), true, false),

            // 3. LeetCode Example 3: Overlapping dead-end
            new TestCase("LC Ex 3: catsandog", "catsandog", Arrays.asList("cats", "dog", "sand", "and", "cat"), false, false),

            // 4. Greedy trap: greedy takes "car" leaving "s" -> fail; takes "ca" + "rs" -> pass
            new TestCase("Greedy Trap: cars", "cars", Arrays.asList("car", "ca", "rs"), true, false),

            // 5. Single character match
            new TestCase("Single Char Match", "a", Arrays.asList("a"), true, false),

            // 6. Single character mismatch
            new TestCase("Single Char Mismatch", "a", Arrays.asList("b"), false, false),

            // 7. Repeated matching characters
            new TestCase("Repeated Chars: aaaaaaa", "aaaaaaa", Arrays.asList("aaaa", "aaa"), true, false),

            // 8. TLE Trap: Exponential branch tree without memoization
            new TestCase("TLE Trap: aaaaab", "aaaaab", Arrays.asList("a", "aa", "aaa", "aaaa"), false, false),

            // 9. Exact full word match
            new TestCase("Single Word Match", "developer", Arrays.asList("developer"), true, false),

            // 10. Multiple prefix ties
            new TestCase("Prefix Ties: abcd", "abcd", Arrays.asList("a", "abc", "b", "cd"), true, false),

            // 11. Disjoint words not in string
            new TestCase("Disjoint Words", "xyz", Arrays.asList("a", "b", "c"), false, false),

            // 12. Segmentable with single-char words
            new TestCase("Single-char words: bb", "bb", Arrays.asList("a", "b", "bbb", "bbbb"), true, false),

            // 13. Complex sentence
            new TestCase("Multi-word: programcreek", "programcreek", Arrays.asList("program", "creek"), true, false),

            // 14. Stress test (100 'a's) - skips pure recursion to avoid TLE
            buildStressTestCase()
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            boolean userRes = wordBreakUser(tc.s, tc.wordDict);
            boolean backRes = wordBreakTabulationBackward(tc.s, tc.wordDict);
            boolean fwdRes = wordBreakTabulationForward(tc.s, tc.wordDict);
            boolean memoRes = wordBreakMemoization(tc.s, tc.wordDict);
            boolean trieRes = wordBreakTrie(tc.s, tc.wordDict);
            boolean bitmaskRes = wordBreakBitmask(tc.s, tc.wordDict);

            boolean recRes = tc.skipRecursion ? tc.expected : wordBreakRecursion(tc.s, tc.wordDict);

            boolean pass = (userRes == tc.expected)
                    && (backRes == tc.expected)
                    && (fwdRes == tc.expected)
                    && (memoRes == tc.expected)
                    && (trieRes == tc.expected)
                    && (bitmaskRes == tc.expected)
                    && (recRes == tc.expected);

            if (pass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-36s => Result: %b%n", (i + 1), tc.name, userRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-36s => Expected: %b | User:%b Back:%b Fwd:%b Memo:%b Trie:%b Bitmask:%b%n",
                        (i + 1), tc.name, tc.expected, userRes, backRes, fwdRes, memoRes, trieRes, bitmaskRes);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces for demonstration
        wordBreakWithTrace("leetcode", Arrays.asList("leet", "code"));
        wordBreakWithTrace("cars", Arrays.asList("car", "ca", "rs"));
        wordBreakWithTrace("catsandog", Arrays.asList("cats", "dog", "sand", "and", "cat"));

        // Demonstration of Follow-Up 2: 10M Scale Architecture with Bloom Filter
        runFollowUp2Demonstration();
    }

    private static void runFollowUp2Demonstration() {
        System.out.println("============================================================================");
        System.out.println(" Follow-Up 2 Demonstration: Multi-Tier Architecture at Scale");
        System.out.println(" (Bloom Filter Tier 1 + External Storage Tier 2 + Inverted Candidate Query)");
        System.out.println("============================================================================");

        BloomFilter bloom = new BloomFilter(10000, 0.01);
        ExternalDictionaryStore store = new ExternalDictionaryStore();

        // Populate with target words plus simulated background vocabulary
        List<String> validWords = Arrays.asList("leet", "code", "apple", "pen", "cars", "car", "ca", "rs");
        for (String w : validWords) {
            bloom.add(w);
            store.insert(w);
        }

        // Add 2,000 distractor words
        for (int i = 0; i < 2000; i++) {
            String distractor = "dummyword" + i;
            bloom.add(distractor);
            store.insert(distractor);
        }

        String testStr = "leetcode";
        boolean res = wordBreakLargeScale(testStr, bloom, store, 10);
        System.out.printf("Test String: \"%s\"%n", testStr);
        System.out.printf("Result: %b (Expected: true)%n", res);
        System.out.printf("Actual Disk/External Store Lookups: %d (avoided thousands of redundant disk reads!)%n",
                store.getDiskLookups());

        store.resetCounter();
        String failedStr = "catsandog";
        boolean resFail = wordBreakLargeScale(failedStr, bloom, store, 10);
        System.out.printf("Test String: \"%s\"%n", failedStr);
        System.out.printf("Result: %b (Expected: false)%n", resFail);
        System.out.printf("Actual Disk/External Store Lookups on Failure: %d%n", store.getDiskLookups());
        System.out.println("============================================================================");
    }

    private static TestCase buildStressTestCase() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('a');
        }
        return new TestCase("Stress Test: 100 'a's", sb.toString(), Arrays.asList("a", "aa", "aaa"), true, true);
    }
}
