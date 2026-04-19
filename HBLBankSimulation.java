import java.io.*;
import java.util.*;

public class HBLBankSimulation {
    private static final String DATABASE_DIR = "hbl_accounts/";
    private static Scanner sc = new Scanner(System.in);
    private static String currentUser = "";

    public static void main(String[] args) {
        // Folder banana jahan sari files save hongi
        File dir = new File(DATABASE_DIR);
        if (!dir.exists()) dir.mkdir();

        while (true) {
            System.out.println("\n--- Welcome to HBL Digital ---");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Select Option: ");
            int choice = getIntInput();

            if (choice == 1) register();
            else if (choice == 2) login();
            else if (choice == 3) break;
            else System.out.println("Invalid option!");
        }
    }

    private static void register() {
        System.out.print("Enter New Username: ");
        String user = sc.nextLine();
        File file = new File(DATABASE_DIR + user + ".txt");
        if (file.exists()) {
            System.out.println("User already exists!");
            return;
        }
        System.out.print("Set Password: ");
        String pass = sc.nextLine();
        
        // Account banne par 500 PKR bonus milta hai
        saveData(user, pass, 500.0, "Account Created: +500.0");
        System.out.println("Account created! 500 PKR Welcome Bonus added.");
    }

    private static void login() {
        System.out.print("Username: ");
        String user = sc.nextLine();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        if (validate(user, pass)) {
            currentUser = user;
            dashboard();
        } else {
            System.out.println("Login Failed! Incorrect credentials.");
        }
    }

    private static void dashboard() {
        while (true) {
            System.out.println("\n--- Dashboard [" + currentUser + "] ---");
            System.out.println("1. Check Balance");
            System.out.println("2. Send Money (Transfer)");
            System.out.println("3. Transaction History");
            System.out.println("4. Logout");
            System.out.print("Select: ");
            int choice = getIntInput();

            if (choice == 1) showBalance();
            else if (choice == 2) sendMoney();
            else if (choice == 3) showHistory();
            else if (choice == 4) break;
        }
    }

    private static void showBalance() {
        String[] data = readData(currentUser);
        System.out.println("Current Balance: PKR " + data[2]);
    }

    private static void sendMoney() {
        System.out.print("Receiver's Username: ");
        String receiver = sc.nextLine();
        File recFile = new File(DATABASE_DIR + receiver + ".txt");
        
        if (!recFile.exists()) {
            System.out.println("Error: Receiver account not found!");
            return;
        }

        System.out.print("Enter Amount to Send: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        String[] senderData = readData(currentUser);
        double senderBalance = Double.parseDouble(senderData[2]);

        if (amount > senderBalance) {
            System.out.println("Insufficient funds!");
            return;
        }

        // Sender ki file update karein
        saveData(currentUser, senderData[1], (senderBalance - amount), "Sent " + amount + " to " + receiver);
        
        // Receiver ki file update karein
        String[] recData = readData(receiver);
        saveData(receiver, recData[1], (Double.parseDouble(recData[2]) + amount), "Received " + amount + " from " + currentUser);

        System.out.println("Transfer Successful! PKR " + amount + " sent to " + receiver);
    }

    private static void showHistory() {
        try (BufferedReader br = new BufferedReader(new FileReader(DATABASE_DIR + currentUser + ".txt"))) {
            String line;
            System.out.println("\n--- Transaction History for " + currentUser + " ---");
            // Skip pehli 3 lines (Username, Pass, Balance)
            br.readLine(); br.readLine(); br.readLine();
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("Could not read history.");
        }
    }

    // --- Core File Handling Logic ---

    private static void saveData(String user, String pass, double balance, String log) {
        StringBuilder history = new StringBuilder();
        File file = new File(DATABASE_DIR + user + ".txt");
        
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                br.readLine(); br.readLine(); br.readLine(); // skip metadata
                String line;
                while ((line = br.readLine()) != null) history.append(line).append("\n");
            } catch (Exception e) {}
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(user);
            pw.println(pass);
            pw.println(balance);
            pw.print(history.toString());
            pw.println(new Date() + " | " + log);
        } catch (IOException e) {
            System.out.println("Error saving data!");
        }
    }

    private static String[] readData(String user) {
        String[] data = new String[3];
        try (BufferedReader br = new BufferedReader(new FileReader(DATABASE_DIR + user + ".txt"))) {
            data[0] = br.readLine(); // Username
            data[1] = br.readLine(); // Password
            data[2] = br.readLine(); // Balance
            return data;
        } catch (IOException e) { return null; }
    }

    private static boolean validate(String user, String pass) {
        String[] data = readData(user);
        return data != null && data[1].equals(pass);
    }

    private static int getIntInput() {
        try {
            int i = sc.nextInt();
            sc.nextLine();
            return i;
        } catch (Exception e) {
            sc.nextLine();
            return -1;
        }
    }
}
