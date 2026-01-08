import java.util.*;
import java.io.*;

public class SilentPulse {
    // --- SETTINGS ---
    private static final int SYNC_WINDOW_MS = 300; // Time window to be "accurate"
    private static final String SECRET_MESSAGE_CODE = "3 4 3"; // Spaces: 3, 4, 3 (Represents: A, B, A)
    
    // --- ANSI COLORS ---
    private static final String RESET = "\u001B[0m";
    private static final String GOLD = "\u001B[33;1m";  // Success
    private static final String RED = "\u001B[31m";    // Failure
    private static final String GRAY = "\u001B[90m";   // Default Static
    private static final String CYAN = "\u001B[36m";   // Space Phase

    private static long lastChangeTime = 0;
    private static long lastInputTime = 0;
    private static boolean inputReceived = false;
    private static int successCount = 0;

    public static void main(String[] args) throws Exception {
        String[] codes = SECRET_MESSAGE_CODE.split(" ");
        Scanner inputScanner = new Scanner(System.in);

        System.out.println("--- INITIALIZING TEMPORAL SYNC ---");
        System.out.println("Observation: Press [ENTER] exactly when the spaces end and text begins.");
        System.out.println("Starting in 3 seconds...");
        Thread.sleep(3000);

        // Thread to listen for User Input (Enter key)
        Thread listener = new Thread(() -> {
            while (true) {
                inputScanner.nextLine();
                lastInputTime = System.currentTimeMillis();
                inputReceived = true;
            }
        });
        listener.setDaemon(true);
        listener.start();

        for (String code : codes) {
            int spaceCount = Integer.parseInt(code);

            // PHASE 1: SPACES (The Void)
            System.out.print(CYAN + " [WAITING] " + RESET);
            for (int i = 0; i < spaceCount; i++) {
                System.out.print("  "); 
                Thread.sleep(500); // Pulse speed
            }
            
            // PHASE 2: TEXT (The Static) - The trigger point
            lastChangeTime = System.currentTimeMillis();
            inputReceived = false; 
            
            String randomStatic = generateStatic(10);
            Thread.sleep(200); // Small window to react

            // Calculate Accuracy
            if (inputReceived && Math.abs(lastInputTime - lastChangeTime) < SYNC_WINDOW_MS) {
                System.out.println(GOLD + randomStatic + " [SYNCED]" + RESET);
                successCount++;
            } else {
                System.out.println(RED + randomStatic + " [NOISE]" + RESET);
            }
            
            Thread.sleep(1000); // Gap before next sequence
        }

        // REVELATION
        System.out.println("\n--- EVALUATING SIGNAL ---");
        if (successCount >= codes.length - 1) {
            System.out.print("DECODED MESSAGE: " + GOLD);
            for (String code : codes) {
                char decoded = (char) ('A' + Integer.parseInt(code) - 3);
                System.out.print(decoded);
            }
            System.out.println(RESET);
        } else {
            System.out.println(RED + "SIGNAL LOST: Sync too low to decipher." + RESET);
        }
    }

    private static String generateStatic(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        while (sb.length() < length) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
