public final class Booleans {
    private Booleans() {}

    public static boolean parseBoolean(String value) {
        return value != null && value.equalsIgnoreCase("true");
    }
}

