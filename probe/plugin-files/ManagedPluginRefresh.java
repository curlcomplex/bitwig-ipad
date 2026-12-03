import java.util.HashMap;
import java.util.Map;

public final class ManagedPluginRefresh {
    private static final Map<String, Object> pending = new HashMap<>();
    private static boolean scheduled;

    public static synchronized void request(String clap, String vst3) {
        if (clap != null) pending.put(clap, new Object());
        if (vst3 != null) pending.put(vst3, new Object());
        schedule();
    }

    private static void schedule() {
        if (pending.isEmpty() || scheduled) return;
        scheduled = true;
        try {
            if (!PluginRefreshAccess.schedule(ManagedPluginRefresh::refresh)) scheduled = false;
        } catch (RuntimeException error) {
            scheduled = false;
            throw error;
        }
    }

    private static void refresh() {
        Map<String, Object> batch;
        synchronized (ManagedPluginRefresh.class) {
            batch = Map.copyOf(pending);
        }
        try {
            PluginRefreshAccess.visitLocations((configured, scan) -> {
                if (configured == null) return;
                String path = configured.getAbsolutePath();
                Object token = batch.get(path);
                if (token == null || !scan.getAsBoolean()) return;
                synchronized (ManagedPluginRefresh.class) {
                    pending.remove(path, token);
                }
            });
        } finally {
            synchronized (ManagedPluginRefresh.class) {
                scheduled = false;
                // New changes during this scan can run immediately. A missing scanner
                // is retried on the next activation instead of spinning.
                if (pending.entrySet().stream().anyMatch(entry -> batch.get(entry.getKey()) != entry.getValue()))
                    schedule();
            }
        }
    }
}
