import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public class UserManager {
    private static final Map<String, String[]> USERS = new HashMap<>();

    private static Path file() {
        Path dir = Paths.get(System.getProperty("user.home"), "MediStockData");
        try { Files.createDirectories(dir); } catch (IOException e) { }
        return dir.resolve("users.csv");
    }

    public static void load() {
        USERS.clear();
        Path f = file();
        if (!Files.exists(f)) {
            USERS.put("manager", new String[]{hash("manager123"), "Manager"});
            USERS.put("pharmacist", new String[]{hash("pharma123"), "Pharmacist"});
            save();
            return;
        }
        try (BufferedReader r = Files.newBufferedReader(f)) {
            String line = r.readLine();
            while ((line = r.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length == 3) USERS.put(p[0], new String[]{p[1], p[2]});
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void save() {
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file()))) {
            w.println("username,passwordHash,role");
            for (Map.Entry<String, String[]> e : USERS.entrySet())
                w.println(e.getKey() + "," + e.getValue()[0] + "," + e.getValue()[1]);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static String authenticate(String user, String pass) {
        String[] rec = USERS.get(user);
        if (rec != null && rec[0].equals(hash(pass))) return rec[1];
        return null;
    }

    private static String hash(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}