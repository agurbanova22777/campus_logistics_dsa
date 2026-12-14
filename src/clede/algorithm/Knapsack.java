package clede.algorithm;

import clede.model.Package;

public class Knapsack {
    /**
     * Selects the highest-priority 0/1 package combination under two limits.
     * dp[i][w][v] stores the best priority using the first i packages with
     * weight capacity w and volume capacity v.  The final backwards pass
     * reconstructs which packages produced the optimum.
     */
    public static Package[] select(Package[] packages, int weight, int volume) {
        if (weight < 0 || volume < 0 || weight > 200 || volume > 200 || packages.length > 100)
            throw new IllegalArgumentException("Demo limits: 100 packages and capacities 0..200");
        int n = packages.length;
        int[][][] dp = new int[n + 1][weight + 1][volume + 1];
        for (int i = 1; i <= n; i++) {
            Package p = packages[i - 1];
            for (int w = 0; w <= weight; w++) {
                for (int v = 0; v <= volume; v++) {
                    // Option 1: do not load this package.
                    dp[i][w][v] = dp[i - 1][w][v];
                    if (p.getWeight() <= w && p.getVolume() <= v) {
                        // Option 2: load it and use the previous package layer.
                        int take = p.getPriority() + dp[i - 1][w - p.getWeight()][v - p.getVolume()];
                        if (take > dp[i][w][v]) dp[i][w][v] = take;
                    }
                }
            }
        }
        Package[] chosen = new Package[n];
        int count = 0, w = weight, v = volume;
        for (int i = n; i > 0; i--) {
            if (dp[i][w][v] != dp[i - 1][w][v]) {
                Package p = packages[i - 1];
                chosen[count++] = p; w -= p.getWeight(); v -= p.getVolume();
            }
        }
        Package[] result = new Package[count];
        for (int i = 0; i < count; i++) result[i] = chosen[count - 1 - i];
        return result;
    }
}
