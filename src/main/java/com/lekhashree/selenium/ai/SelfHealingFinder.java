package com.lekhashree.selenium.ai;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Self-healing locator engine (Q10 Task 46).
 * 1) Every successful lookup stores a "fingerprint" (tag, attributes, visible text) of the element.
 * 2) When the primary locator fails, all candidates with the same tag are scored against the
 *    fingerprint (weighted attribute match + class overlap + text similarity).
 * 3) The best candidate above the threshold is used, and a replacement locator is reported.
 */
public class SelfHealingFinder {

    private static final Logger log = LogManager.getLogger(SelfHealingFinder.class);

    public record Fingerprint(String tag, Map<String, String> attrs, String text) {
    }

    private static final Map<String, Fingerprint> STORE = new ConcurrentHashMap<>();
    private static final List<String> HEALING_EVENTS = new CopyOnWriteArrayList<>();

    private static final double THRESHOLD = 0.45;
    private static final double TEXT_WEIGHT = 4.0;
    private static final String[] ATTRIBUTES = {
            "id", "name", "class", "type", "placeholder", "aria-label", "data-testid", "value"};
    private static final Map<String, Double> WEIGHTS = Map.of(
            "id", 3.0, "name", 4.0, "class", 2.0, "type", 1.0,
            "placeholder", 3.0, "aria-label", 3.0, "data-testid", 5.0, "value", 1.0);

    private final WebDriver driver;

    public SelfHealingFinder(WebDriver driver) {
        this.driver = driver;
    }

    public static List<String> getHealingEvents() {
        return List.copyOf(HEALING_EVENTS);
    }

    public static void reset() {
        STORE.clear();
        HEALING_EVENTS.clear();
    }

    public WebElement find(String logicalName, By primary) {
        try {
            WebElement element = driver.findElement(primary);
            STORE.put(logicalName, fingerprint(element));
            return element;
        } catch (NoSuchElementException e) {
            Fingerprint known = STORE.get(logicalName);
            if (known == null) {
                throw e; // nothing learned yet - cannot heal
            }
            WebElement healed = heal(known);
            if (healed == null) {
                throw e;
            }
            String event = "HEALED '" + logicalName + "': " + primary
                    + " failed -> suggested locator " + suggestLocator(healed);
            HEALING_EVENTS.add(event);
            log.warn(event);
            return healed;
        }
    }

    private Fingerprint fingerprint(WebElement el) {
        Map<String, String> attrs = new LinkedHashMap<>();
        for (String a : ATTRIBUTES) {
            String v = el.getDomAttribute(a);
            if (v != null && !v.isBlank()) {
                attrs.put(a, v.trim());
            }
        }
        return new Fingerprint(el.getTagName(), attrs, el.getText() == null ? "" : el.getText().trim());
    }

    private WebElement heal(Fingerprint fp) {
        double max = maxScore(fp);
        if (max == 0) {
            return null;
        }
        WebElement best = null;
        double bestScore = 0;
        for (WebElement candidate : driver.findElements(By.tagName(fp.tag()))) {
            if (!candidate.isDisplayed()) {
                continue;
            }
            double score = score(fp, fingerprint(candidate)) / max;
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        log.info("Best healing candidate score = {}", String.format("%.2f", bestScore));
        return bestScore >= THRESHOLD ? best : null;
    }

    private double maxScore(Fingerprint fp) {
        double max = fp.text().isBlank() ? 0 : TEXT_WEIGHT;
        for (String key : fp.attrs().keySet()) {
            max += WEIGHTS.getOrDefault(key, 1.0);
        }
        return max;
    }

    private double score(Fingerprint expected, Fingerprint actual) {
        double score = 0;
        for (Map.Entry<String, String> e : expected.attrs().entrySet()) {
            String other = actual.attrs().get(e.getKey());
            if (other == null) {
                continue;
            }
            double weight = WEIGHTS.getOrDefault(e.getKey(), 1.0);
            if ("class".equals(e.getKey())) {
                score += weight * jaccard(e.getValue(), other);
            } else if (e.getValue().equalsIgnoreCase(other)) {
                score += weight;
            }
        }
        String a = normalize(expected.text());
        String b = normalize(actual.text());
        if (!a.isEmpty() && !b.isEmpty()) {
            if (a.equals(b)) {
                score += TEXT_WEIGHT;
            } else if (a.contains(b) || b.contains(a)) {
                score += TEXT_WEIGHT / 2;
            }
        }
        return score;
    }

    private double jaccard(String x, String y) {
        Set<String> a = new HashSet<>(Arrays.asList(x.split("\\s+")));
        Set<String> b = new HashSet<>(Arrays.asList(y.split("\\s+")));
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        a.retainAll(b);
        return union.isEmpty() ? 0 : (double) a.size() / union.size();
    }

    private String normalize(String s) {
        return s == null ? "" : s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    /** Builds the most stable locator for the healed element (test attribute > id > name > css). */
    public String suggestLocator(WebElement el) {
        String testId = el.getDomAttribute("data-testid");
        if (testId != null && !testId.isBlank()) {
            return "By.cssSelector(\"[data-testid='" + testId + "']\")";
        }
        String id = el.getDomAttribute("id");
        if (id != null && !id.isBlank()) {
            return "By.id(\"" + id + "\")";
        }
        String name = el.getDomAttribute("name");
        if (name != null && !name.isBlank()) {
            return "By.name(\"" + name + "\")";
        }
        return "By.xpath(\"//" + el.getTagName() + "[normalize-space()='" + el.getText().trim() + "']\")";
    }
}
