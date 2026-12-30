package range;

public record Radius(double blocks, String source, int color) {
    public static String material(double radius) {
        if (radius == 50) return "Eisen";
        if (radius == 85) return "Gold";
        if (radius == 120) return "Smaragd";
        if (radius == 185) return "Diamant";
        if (radius == 250) return "Netherit";
        return "";
    }

    public static boolean valid(double n) {
        return Double.isFinite(n) && n >= 0 && n <= 60000000;
    }

    public static Radius resolve(int tier, double server, Double local, Double fallback) {
        if (local != null) return new Radius(local, "Manuell", 0xFFFFBD55);
        if (valid(server)) return new Radius(server, "Paper", 0xFF63FF9E);
        if (fallback != null) return new Radius(fallback, "Manuell", 0xFFFFBD55);
        return new Radius(10 * tier + 10, "Vanilla?", 0xFF55DFFF);
    }
}
