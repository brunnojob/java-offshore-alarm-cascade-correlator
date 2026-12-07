import java.io.*;
import java.util.*;
import java.util.stream.*;

public class Main {
    static double numeric(String value) {
        double v = Double.parseDouble(value);
        if (!Double.isFinite(v)) throw new IllegalArgumentException("finite number required");
        return v;
    }
    static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
    static List<String[]> input(int columns) throws IOException {
        var rows = new ArrayList<String[]>();
        var reader = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = reader.readLine()) != null) {
            require(rows.size() < 100000, "input limit exceeded");
            require(line.length() <= 8192, "input record too large");
            var row = line.split(",", -1);
            require(row.length == columns && Arrays.stream(row).noneMatch(String::isBlank), "invalid CSV row");
            rows.add(row);
        }
        require(!rows.isEmpty(), "missing input");
        return rows;
    }
    public static void main(String[] args) {
        try {
            if (Arrays.equals(args, new String[] {"--help"})) {
                System.out.println("Usage: alarm-cascade [--demo [--fast] | --self-test | --help]");
                System.out.println("With no flags, read time,tag,parent CSV from stdin.");
            } else if (Arrays.equals(args, new String[] {"--demo"}) ||
                       Arrays.equals(args, new String[] {"--demo", "--fast"})) {
                demo(args.length == 2);
            } else if (Arrays.equals(args, new String[] {"--self-test"})) {
                test();
                System.out.println("tests passed");
            } else {
                require(args.length == 0, "unsupported command arguments");
                run();
            }
        } catch (Exception e) { System.err.println(e.getMessage()); System.exit(2); }
    }

    record Alarm(double time, String tag, String parent) {}
    record Cluster(Alarm root, List<Alarm> members) {}
    static List<Cluster> correlate(List<Alarm> alarms, double window) {
        var clusters = new ArrayList<Cluster>(); double last = -1;
        for (var a : alarms) {
            require(a.time >= 0 && a.time >= last, "alarms must be chronological"); last = a.time;
            Cluster match = null;
            for (int i = clusters.size() - 1; i >= 0; i--) {
                var c = clusters.get(i); if (a.time - c.root.time > window) continue;
                if (c.members.stream().anyMatch(p -> p.tag.equals(a.parent))) { match = c; break; }
            }
            if (match == null) { var members = new ArrayList<Alarm>(); members.add(a); clusters.add(new Cluster(a, members)); }
            else match.members.add(a);
        }
        return clusters;
    }
    static void test() {
        var clusters = correlate(List.of(new Alarm(0, "power", "-"), new Alarm(1, "pump", "power"), new Alarm(2, "flow", "pump"), new Alarm(20, "flow", "pump")), 5);
        require(clusters.size() == 2 && clusters.get(0).members.size() == 3, "cascade mismatch");
        require(correlate(List.of(new Alarm(0, "x", "unknown")), 5).size() == 1, "orphan dropped");
    }
    static void demo(boolean fast) throws InterruptedException {
        var scenario = List.of(
            new Alarm(0.0, "BUS-B4.UNDERVOLT", "-"),
            new Alarm(0.4, "VFD-P204.TRIP", "BUS-B4.UNDERVOLT"),
            new Alarm(1.2, "P204.LOW-FLOW", "VFD-P204.TRIP"),
            new Alarm(2.8, "HX-110.COOLING-LOW", "P204.LOW-FLOW"),
            new Alarm(8.2, "PT-110.BAD-QUALITY", "-"),
            new Alarm(8.8, "PI-110.INVALID", "PT-110.BAD-QUALITY")
        );
        boolean color = (System.console() != null || Boolean.getBoolean("alarmCascade.ansi")) &&
                        System.getenv().getOrDefault("NO_COLOR", "").isEmpty();
        String reset = color ? "\033[0m" : "";
        System.out.printf("%sNorth Deck | Utilities alarm replay | SIMULATED%s%n",
            color ? "\033[1;36m" : "", reset);
        System.out.println("Sequence of events | Event time in seconds | Correlation window 5.0 s");
        System.out.println();
        System.out.println("   t (s)   TAG                       LIKELY ROOT               EVENT");
        var received = new ArrayList<Alarm>();
        for (Alarm alarm : scenario) {
            received.add(alarm);
            var cluster = correlate(received, 5).stream()
                .filter(c -> c.members.contains(alarm)).findFirst().orElseThrow();
            boolean root = cluster.root.equals(alarm);
            String tone = color ? (root ? "\033[31m" : "\033[33m") : "";
            System.out.printf(Locale.ROOT, "  %6.2f   %-24s  %-24s  %s%s%s%n",
                alarm.time, alarm.tag, cluster.root.tag, tone, root ? "FIRST IN GROUP" : "CORRELATED", reset);
            System.out.flush();
            if (!fast) Thread.sleep(550);
        }
        System.out.println();
        for (Cluster cluster : correlate(received, 5)) {
            System.out.printf(Locale.ROOT, "%s | %d event(s)%n", cluster.root.tag, cluster.members.size());
        }
    }

    static void run() throws IOException {
        var alarms = new ArrayList<Alarm>(); for (var r : input(3)) alarms.add(new Alarm(numeric(r[0]), r[1], r[2]));
        for (var c : correlate(alarms, 5)) System.out.printf(Locale.ROOT, "root=%s,time=%.3f,count=%d,members=%s%n", c.root.tag, c.root.time, c.members.size(), c.members.stream().map(Alarm::tag).collect(Collectors.joining("|")));
    }

}
