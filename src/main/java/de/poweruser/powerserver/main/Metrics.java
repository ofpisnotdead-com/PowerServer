package de.poweruser.powerserver.main;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class Metrics {

    private static final Map<String, LongAdder> counters = new ConcurrentHashMap<String, LongAdder>();
    private static volatile String gauges = "";

    private Metrics() {}

    public static void increment(String name, String... labels) {
        counters.computeIfAbsent(series(name, labels), k -> new LongAdder()).increment();
    }

    public static void setGauges(String text) {
        gauges = text;
    }

    public static String series(String name, String... labels) {
        if(labels.length == 0) { return name; }
        StringBuilder sb = new StringBuilder(name).append('{');
        for(int i = 0; i + 1 < labels.length; i += 2) {
            if(i > 0) {
                sb.append(',');
            }
            sb.append(labels[i]).append("=\"").append(escape(labels[i + 1])).append('"');
        }
        return sb.append('}').toString();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    public static String render() {
        StringBuilder sb = new StringBuilder();
        String lastName = null;
        for(Map.Entry<String, LongAdder> entry: new TreeMap<String, LongAdder>(counters).entrySet()) {
            String key = entry.getKey();
            int brace = key.indexOf('{');
            String name = brace < 0 ? key : key.substring(0, brace);
            if(!name.equals(lastName)) {
                sb.append("# TYPE ").append(name).append(" counter\n");
                lastName = name;
            }
            sb.append(key).append(' ').append(entry.getValue().sum()).append('\n');
        }
        return sb.append(gauges).toString();
    }

    public static class Gauges {
        private final StringBuilder sb = new StringBuilder();
        private String lastName;

        public Gauges add(String name, long value, String... labels) {
            if(!name.equals(this.lastName)) {
                this.sb.append("# TYPE ").append(name).append(" gauge\n");
                this.lastName = name;
            }
            this.sb.append(series(name, labels)).append(' ').append(value).append('\n');
            return this;
        }

        @Override
        public String toString() {
            return this.sb.toString();
        }
    }
}
