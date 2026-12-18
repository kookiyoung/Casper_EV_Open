package casper.ev.open.app;

import android.content.Context;
import java.util.List;

/**
 * Abstraction for cloud driving-log synchronization (Google Apps Script, Supabase, Firestore, etc.).
 */
interface CloudSyncTransport {

    final class SyncResult {
        final boolean ok;
        final String message;

        SyncResult(boolean ok, String message) {
            this.ok = ok;
            this.message = message != null ? message : "";
        }
    }

    boolean isConfigured(Context ctx);

    SyncResult uploadBatch(Context ctx, List<DrivingLogStore.SessionRecord> batch);
}
