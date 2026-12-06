package name.cheems.butcher.client;

public final class CorruptionClientData {

    private static int stage = 0;
    private static int corruption = 0;

    private CorruptionClientData() {
    }

    public static int getStage() {
        return stage;
    }

    public static int getCorruption() {
        return corruption;
    }

    public static void setData(int newStage, int newCorruption) {
        stage = Math.max(0, Math.min(3, newStage));
        corruption = Math.max(0, Math.min(100, newCorruption));
    }

    public static void reset() {
        stage = 0;
        corruption = 0;
    }
}