package com.lekhashree.selenium.reporting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Centralised failure/execution report (Q8 Task 40, Q9 Task 45).
 * Collects one row per test (name, status, reason, category, screenshot, timestamp) and writes a
 * separate CSV + HTML report per browser to target/reports/&lt;browser&gt;/.
 */
public final class ReportWriter {

    private static final Logger log = LogManager.getLogger(ReportWriter.class);

    public record ResultRow(String testName, String browser, String status, String failureReason,
                            String category, String suggestion, String screenshot,
                            String timestamp, long durationMs) {
    }

    private static final Map<String, List<ResultRow>> ROWS = new ConcurrentHashMap<>();

    private ReportWriter() {
    }

    public static void add(ResultRow row) {
        ROWS.computeIfAbsent(row.browser(), k -> Collections.synchronizedList(new ArrayList<>())).add(row);
    }

    public static void clear() {
        ROWS.clear();
    }

    public static void writeAll() {
        for (Map.Entry<String, List<ResultRow>> entry : ROWS.entrySet()) {
            List<ResultRow> copy;
            synchronized (entry.getValue()) {
                copy = new ArrayList<>(entry.getValue());
            }
            write(entry.getKey(), copy);
        }
    }

    private static void write(String browser, List<ResultRow> rows) {
        try {
            Path dir = Paths.get("target", "reports", browser);
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("execution-report.csv"), buildCsv(rows), StandardCharsets.UTF_8);
            Files.writeString(dir.resolve("execution-report.html"), buildHtml(browser, rows, dir),
                    StandardCharsets.UTF_8);
            log.info("Report written: {}", dir.resolve("execution-report.html").toAbsolutePath());
        } catch (Exception e) {
            log.error("Could not write report for {}: {}", browser, e.getMessage());
        }
    }

    private static String buildCsv(List<ResultRow> rows) {
        StringBuilder sb = new StringBuilder("Timestamp,Test,Browser,Status,Category,Failure Reason,Screenshot\n");
        for (ResultRow r : rows) {
            sb.append(csv(r.timestamp())).append(',').append(csv(r.testName())).append(',')
                    .append(csv(r.browser())).append(',').append(csv(r.status())).append(',')
                    .append(csv(r.category())).append(',').append(csv(r.failureReason())).append(',')
                    .append(csv(r.screenshot())).append('\n');
        }
        return sb.toString();
    }

    private static String buildHtml(String browser, List<ResultRow> rows, Path reportDir) {
        long pass = rows.stream().filter(r -> "PASS".equals(r.status())).count();
        long fail = rows.stream().filter(r -> "FAIL".equals(r.status())).count();
        long skip = rows.stream().filter(r -> "SKIP".equals(r.status())).count();

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Execution Report - ")
                .append(esc(browser)).append("</title><style>")
                .append("body{font-family:Arial,sans-serif;margin:24px}table{border-collapse:collapse;width:100%}")
                .append("th,td{border:1px solid #ccc;padding:6px 8px;font-size:13px;text-align:left;vertical-align:top}")
                .append("th{background:#f0f0f0}.PASS{color:#0a7a2f;font-weight:bold}")
                .append(".FAIL{color:#c0152f;font-weight:bold}.SKIP{color:#b07a00;font-weight:bold}")
                .append("</style></head><body>");
        sb.append("<h2>Automation Execution Report - ").append(esc(browser)).append("</h2>");
        sb.append("<p>Total: ").append(rows.size()).append(" | <span class='PASS'>Passed: ").append(pass)
                .append("</span> | <span class='FAIL'>Failed: ").append(fail)
                .append("</span> | <span class='SKIP'>Skipped: ").append(skip).append("</span></p>");
        sb.append("<table><tr><th>Timestamp</th><th>Test</th><th>Status</th><th>Category</th>")
                .append("<th>Failure reason</th><th>Suggested action</th><th>Screenshot</th></tr>");
        for (ResultRow r : rows) {
            sb.append("<tr><td>").append(esc(r.timestamp())).append("</td><td>").append(esc(r.testName()))
                    .append("</td><td class='").append(esc(r.status())).append("'>").append(esc(r.status()))
                    .append("</td><td>").append(esc(r.category())).append("</td><td>")
                    .append(esc(r.failureReason())).append("</td><td>").append(esc(r.suggestion()))
                    .append("</td><td>").append(screenshotLink(r.screenshot(), reportDir)).append("</td></tr>");
        }
        sb.append("</table></body></html>");
        return sb.toString();
    }

    private static String screenshotLink(String screenshot, Path reportDir) {
        if (screenshot == null || screenshot.isEmpty()) {
            return "-";
        }
        String href;
        try {
            href = reportDir.toAbsolutePath().relativize(Paths.get(screenshot)).toString().replace('\\', '/');
        } catch (IllegalArgumentException e) {
            href = Paths.get(screenshot).toUri().toString();
        }
        return "<a href='" + esc(href) + "'>view</a>";
    }

    private static String csv(String s) {
        String v = s == null ? "" : s;
        return "\"" + v.replace("\"", "\"\"").replace("\n", " ") + "\"";
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;");
    }
}
