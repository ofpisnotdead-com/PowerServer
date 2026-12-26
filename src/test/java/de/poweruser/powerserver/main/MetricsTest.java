package de.poweruser.powerserver.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MetricsTest {

    @Test
    void rendersCountersWithTypeLines() {
        Metrics.increment("test_render_total", "kind", "a");
        Metrics.increment("test_render_total", "kind", "a");
        Metrics.increment("test_render_total", "kind", "b");
        String text = Metrics.render();
        assertTrue(text.contains("# TYPE test_render_total counter\ntest_render_total{kind=\"a\"} 2\ntest_render_total{kind=\"b\"} 1\n"), text);
    }

    @Test
    void escapesLabelValues() {
        assertEquals("m{name=\"a\\\"b\\\\c\\nd\"}", Metrics.series("m", "name", "a\"b\\c\nd"));
    }

    @Test
    void appendsTheLatestGauges() {
        Metrics.setGauges(new Metrics.Gauges().add("test_servers", 3, "game", "opflashr").add("test_servers", 1, "game", "other").toString());
        assertTrue(Metrics.render().endsWith("# TYPE test_servers gauge\ntest_servers{game=\"opflashr\"} 3\ntest_servers{game=\"other\"} 1\n"));
    }
}
