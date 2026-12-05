public class Session {
    private static String username;
    private static String role;

    public static void set(String u, String r) { username = u; role = r; }
    public static String getUsername() { return username; }
    public static String getRole() { return role; }
    public static boolean isManager() { return "Manager".equals(role); }
}