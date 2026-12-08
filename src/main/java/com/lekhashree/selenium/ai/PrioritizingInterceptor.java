package com.lekhashree.selenium.ai;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI-driven test optimization (Q10 Task 50): risk-based prioritisation.
 * risk = 0.7 x failureRate + 0.3 x recency(last failure)   (history from ai/test-history.csv)
 * - tests with the highest risk run first -> failures are discovered earlier
 * - brand-new tests (no history) get a medium risk of 0.5
 * - optional pruning: -Dai.prune.below=0.05 skips stable tests (use for quick smoke runs)
 */
public class PrioritizingInterceptor implements IMethodInterceptor {

    private static final Logger log = LogManager.getLogger(PrioritizingInterceptor.class);

    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
        Map<String, double[]> history = loadHistory();
        double pruneBelow = Double.parseDouble(System.getProperty("ai.prune.below", "-1"));

        List<IMethodInstance> selected = new ArrayList<>();
        for (IMethodInstance m : methods) {
            double risk = risk(m, history);
            if (risk >= pruneBelow) {
                selected.add(m);
            } else {
                log.info("Pruned low-risk test {}", key(m));
            }
        }
        selected.sort(Comparator.<IMethodInstance>comparingDouble(m -> risk(m, history)).reversed());
        for (IMethodInstance m : selected) {
            log.info("Priority order -> {} (risk {})", key(m), String.format("%.2f", risk(m, history)));
        }
        return selected;
    }

    private String key(IMethodInstance m) {
        return m.getMethod().getRealClass().getSimpleName() + "." + m.getMethod().getMethodName();
    }

    private double risk(IMethodInstance m, Map<String, double[]> history) {
        double[] h = history.get(key(m)); // {runs, failures, daysSinceLastFailure}
        if (h == null || h[0] == 0) {
            return 0.5;
        }
        double failureRate = h[1] / h[0];
        double recency = h[1] == 0 ? 0 : 1.0 / (1.0 + h[2]);
        return 0.7 * failureRate + 0.3 * recency;
    }

    private Map<String, double[]> loadHistory() {
        Map<String, double[]> map = new HashMap<>();
        try (InputStream in = PrioritizingInterceptor.class.getResourceAsStream("/ai/test-history.csv")) {
            if (in == null) {
                return map;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split(",");
                map.put(p[0].trim(), new double[]{
                        Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3])});
            }
        } catch (Exception e) {
            log.warn("Could not read test history: {}", e.getMessage());
        }
        return map;
    }
}
