package casper.ev.open.app;

import android.content.Intent;

/**
 * Decoupled Turn-By-Turn navigation state module.
 * Keeps cluster/AA/CP TBT guidance isolated from launcher UI and media widgets.
 */
final class TbtNavigationModule {

    static final class TbtState {
        boolean active;
        int maneuverCode;
        int distanceMeters;
        String roadName = "";
        String instruction = "";
        String source = ""; // "AA" or "CP"
        long updatedMs;

        String formattedDistance() {
            if (!active || distanceMeters < 0) return "";
            if (distanceMeters >= 1000) {
                return String.format(java.util.Locale.US, "%.1f km", distanceMeters / 1000.0);
            }
            return distanceMeters + " m";
        }
    }

    private static volatile TbtState sCurrent = new TbtState();

    private TbtNavigationModule() {
    }

    static TbtState getCurrentState() {
        TbtState st = sCurrent;
        if (st.active && (System.currentTimeMillis() - st.updatedMs) > 120000L) {
            TbtState expired = new TbtState();
            sCurrent = expired;
            return expired;
        }
        return st;
    }

    static void updateFromIntent(Intent intent, String source) {
        if (intent == null) return;
        TbtState st = new TbtState();
        st.active = intent.getBooleanExtra("active", true);
        st.maneuverCode = intent.getIntExtra("maneuver", 0);
        st.distanceMeters = intent.getIntExtra("distance", -1);
        String road = intent.getStringExtra("road");
        String inst = intent.getStringExtra("instruction");
        st.roadName = road != null ? road : "";
        st.instruction = inst != null ? inst : "";
        st.source = source != null ? source : "";
        st.updatedMs = System.currentTimeMillis();
        sCurrent = st;
    }

    static void clear() {
        sCurrent = new TbtState();
    }
}
