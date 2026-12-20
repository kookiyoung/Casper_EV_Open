package casper.ev.open.app;

/**
 * Low-latency 1024-point (64ms @ 16kHz) Hann-windowed FFT + beat-onset pulse analyzer
 * for fast, vivid real-time Gen5W ambient music synchronization.
 */
final class MusicBandAnalyzer {
    static final int N = 1024;

    private static final int[] BAND_LOW  = {  55,  220,  600, 1400, 2800, 4500 };
    private static final int[] BAND_HIGH = { 220,  600, 1400, 2800, 4500, 8000 };
    private static final double[] BAND_GAIN = { 1.3, 1.1, 1.4, 3.2, 5.0, 14.0 };
    static final int[] BAND_COLOR = {
        0xFE0145, // Sub/Kick Bass: Vivid Crimson
        0xFF7835, // Upper Bass: Warm Tangerine
        0xFFE55C, // Low-Mid: Bright Gold
        0x2CFABD, // Mid/Vocal: Emerald Mint
        0x10A3FC, // Upper-Mid: Electric Sapphire
        0xB723EA  // Treble/Hi-Hat: Neon Violet
    };
    static final int[] CLASSIC_COLOR = {
        0xFFD6A5, // Warm Apricot
        0xFFE5B4, // Soft Peach
        0xA8E6CF, // Mint Pastel
        0xA0C4FF, // Soft Sky
        0xBDB2FF, // Lavender Mist
        0xFFC6FF  // Soft Rose
    };
    static final int[] POP_COLOR = {
        0xFFA646, // Warm Amber
        0xFFE55C, // Soft Gold
        0x2CFABD, // Emerald
        0x10D2FC, // Cyan
        0x521CEF, // Indigo
        0xFF78A8  // Coral Pink
    };

    private long lastBeatMs = 0L;
    private double estimatedBpm = 0.0;

    private final double[] real = new double[N];
    private final double[] imag = new double[N];
    private final double[] window = new double[N];
    private final double[] energy = new double[BAND_LOW.length];

    private double slowRms = 45.0;
    private double visSlowRms = 8.0;
    private int selected = -1;
    private int beatStep = 0;

    int lastVisBand = -1;
    int lastVisBrightness = 1;

    MusicBandAnalyzer() {
        for (int i = 0; i < N; i++) {
            window[i] = 0.5 - 0.5 * Math.cos(2.0 * Math.PI * i / (N - 1));
        }
    }

    void reset() {
        slowRms = 45.0;
        visSlowRms = 8.0;
        selected = -1;
        beatStep = 0;
        lastVisBand = -1;
        lastVisBrightness = 1;
        lastBeatMs = 0L;
        estimatedBpm = 0.0;
    }

    private void recordBeatOnset() {
        long now = android.os.SystemClock.elapsedRealtime();
        if (lastBeatMs > 0L) {
            long dt = now - lastBeatMs;
            if (dt >= 330L && dt <= 1150L) {
                double bpm = 60000.0 / dt;
                estimatedBpm = (estimatedBpm <= 1.0) ? bpm : (estimatedBpm * 0.78 + bpm * 0.22);
            }
        }
        lastBeatMs = now;
    }

    int resolveStyle(int prefStyle) {
        if (prefStyle >= 1 && prefStyle <= 3) {
            return prefStyle;
        }
        if (estimatedBpm <= 1.0) {
            return 2; // Default balanced until enough beats are detected
        }
        if (estimatedBpm < 94.0) {
            return 1; // Classic / Ballad (calm)
        }
        if (estimatedBpm <= 122.0) {
            return 2; // Pop / Lounge
        }
        return 3; // Dance / Club (fast)
    }

    int colorForStyle(int band, int style) {
        int[] pal = (style == 1) ? CLASSIC_COLOR : (style == 2 ? POP_COLOR : BAND_COLOR);
        if (band < 0) return pal[0];
        return pal[band % pal.length];
    }

    long colorIntervalMs(int style) {
        if (style == 1) return 800L;
        if (style == 2) return 160L;
        return 45L;
    }

    int brightnessForStyle(int rawLevel, int style) {
        if (style == 1) {
            return Math.max(8, Math.min(10, rawLevel + 2));
        }
        if (style == 2) {
            return Math.max(8, Math.min(11, rawLevel + 2));
        }
        return Math.max(8, Math.min(11, rawLevel + 1));
    }

    String moodLabel(int prefStyle, int effStyle) {
        String name = (effStyle == 1) ? "클래식·잔잔" : (effStyle == 2 ? "팝·라운지" : "댄스·빠름");
        if (prefStyle == 0) {
            return estimatedBpm > 1.0
                ? String.format(java.util.Locale.US, "자동(%d BPM · %s)", Integer.valueOf((int) Math.round(estimatedBpm)), name)
                : "자동(BPM 분석 중 · " + name + ")";
        }
        return name + " 모드";
    }

    int color(int band) {
        if (band < 0) {
            return BAND_COLOR[0];
        }
        return BAND_COLOR[band % BAND_COLOR.length];
    }

    /** Beat-reactive brightness 2..10 (wide contrast so beats visibly pulse!). */
    int brightness(double rms) {
        if (rms < 14.0) {
            slowRms += 0.05 * (Math.max(rms, 24.0) - slowRms);
            return 2;
        }
        double ref = Math.max(slowRms, 24.0);
        double ratio = rms / ref;
        slowRms += (rms > slowRms ? 0.08 : 0.04) * (rms - slowRms);
        int level;
        if (ratio >= 1.45) {
            level = 10;
        } else if (ratio >= 1.22) {
            level = 9;
        } else if (ratio >= 1.02) {
            level = 7;
        } else if (ratio >= 0.80) {
            level = 5;
        } else {
            level = 3;
        }
        return level;
    }

    /** Dominant frequency band (0..5) with beat-accent stepping so colors never freeze on one hue. */
    int band(short[] samples, double rms) {
        if (samples == null || samples.length < N || rms < 14.0) {
            return -1;
        }
        for (int i = 0; i < N; i++) {
            real[i] = samples[i] * window[i];
            imag[i] = 0.0;
        }
        for (int i = 1, j = 0; i < N; i++) {
            int bit = N >> 1;
            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }
            j ^= bit;
            if (i < j) {
                double t = real[i];
                real[i] = real[j];
                real[j] = t;
            }
        }
        for (int len = 2; len <= N; len <<= 1) {
            double angle = -2.0 * Math.PI / len;
            double wrStep = Math.cos(angle);
            double wiStep = Math.sin(angle);
            int half = len >> 1;
            for (int i = 0; i < N; i += len) {
                double wr = 1.0;
                double wi = 0.0;
                for (int j = 0; j < half; j++) {
                    int a = i + j;
                    int b = a + half;
                    double br = real[b] * wr - imag[b] * wi;
                    double bi = real[b] * wi + imag[b] * wr;
                    real[b] = real[a] - br;
                    imag[b] = imag[a] - bi;
                    real[a] += br;
                    imag[a] += bi;
                    double next = wr * wrStep - wi * wiStep;
                    wi = wr * wiStep + wi * wrStep;
                    wr = next;
                }
            }
        }
        for (int b = 0; b < energy.length; b++) {
            energy[b] = 0.0;
        }
        for (int i = 1; i < (N >> 1); i++) {
            double hz = i * (16000.0 / N);
            for (int b = 0; b < BAND_LOW.length; b++) {
                if (hz >= BAND_LOW[b] && hz < BAND_HIGH[b]) {
                    energy[b] += (real[i] * real[i] + imag[i] * imag[i]) * BAND_GAIN[b];
                    break;
                }
            }
        }
        int best = 0;
        for (int b = 1; b < energy.length; b++) {
            if (energy[b] > energy[best]) {
                best = b;
            }
        }
        if (energy[best] <= 0.0) {
            return -1;
        }
        boolean strongBeat = rms > Math.max(slowRms, 24.0) * 1.18;
        if (selected < 0 || energy[best] > energy[selected] * 1.10) {
            selected = best;
        } else if (strongBeat) {
            recordBeatOnset();
            beatStep = (beatStep + 1) % BAND_COLOR.length;
            selected = (best + beatStep) % BAND_COLOR.length;
        }
        return selected;
    }

    /** Analyzes Android Visualizer.getFft() output with fast beat-pulse contrast. */
    boolean analyzeVisualizerFft(byte[] fft, double sampleRateHz) {
        if (fft == null || fft.length < 16 || sampleRateHz <= 0.0) {
            return false;
        }
        int n = fft.length;
        int bins = n >> 1;
        for (int b = 0; b < energy.length; b++) {
            energy[b] = 0.0;
        }
        double totalMagSq = 0.0;
        for (int k = 1; k < bins; k++) {
            double re = fft[k << 1];
            double im = fft[(k << 1) + 1];
            double magSq = re * re + im * im;
            totalMagSq += magSq;
            double hz = k * (sampleRateHz / n);
            for (int b = 0; b < BAND_LOW.length; b++) {
                if (hz >= BAND_LOW[b] && hz < BAND_HIGH[b]) {
                    energy[b] += magSq * BAND_GAIN[b];
                    break;
                }
            }
        }
        double rms = Math.sqrt(totalMagSq / Math.max(1, bins));
        if (rms < 1.1) {
            visSlowRms += 0.05 * (Math.max(rms, 4.0) - visSlowRms);
            lastVisBand = -1;
            lastVisBrightness = 2;
            return false;
        }
        double ref = Math.max(visSlowRms, 4.0);
        double ratio = rms / ref;
        visSlowRms += (rms > visSlowRms ? 0.08 : 0.04) * (rms - visSlowRms);
        if (ratio >= 1.40) lastVisBrightness = 10;
        else if (ratio >= 1.18) lastVisBrightness = 9;
        else if (ratio >= 0.98) lastVisBrightness = 7;
        else if (ratio >= 0.78) lastVisBrightness = 5;
        else lastVisBrightness = 3;

        int best = 0;
        for (int b = 1; b < energy.length; b++) {
            if (energy[b] > energy[best]) {
                best = b;
            }
        }
        if (energy[best] <= 0.0) {
            lastVisBand = -1;
            return true;
        }
        boolean strongBeat = ratio >= 1.18;
        if (selected < 0 || energy[best] > energy[selected] * 1.10) {
            selected = best;
        } else if (strongBeat) {
            recordBeatOnset();
            beatStep = (beatStep + 1) % BAND_COLOR.length;
            selected = (best + beatStep) % BAND_COLOR.length;
        }
        lastVisBand = selected;
        return true;
    }
}
