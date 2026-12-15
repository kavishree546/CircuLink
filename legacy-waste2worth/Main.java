import java.util.*;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        AuthService auth = new AuthService();
        PickupService pickup = new PickupService();
        ScheduleManager schedule = new ScheduleManager();
        User currentUser = null;

        System.out.println("=== Waste2Worth (Unused Material Management System) ===");

        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                // -------- REGISTER --------
                System.out.print("Username: ");
                String u = sc.nextLine().trim();

                if (auth.userExists(u)) {
                    System.out.println("❌ Username already exists!");
                    continue;
                }

                System.out.print("Email: ");
                String e = sc.nextLine().trim();

                System.out.print("Phone Number: ");
                String phone = sc.nextLine().trim();

                String p;
                while (true) {
                    System.out.print("Password (min 6 chars, 1 number, 1 letter): ");
                    p = sc.nextLine();
                    if (isValidPassword(p)) break;
                    System.out.println("⚠️ Weak password! Try again.");
                }

                String r = "";
                while (true) {
                    System.out.println("Choose Role:\n1. Household\n2. Collector");
                    System.out.print("Enter choice: ");

                    int rChoice = sc.nextInt();
                    sc.nextLine();

                    if (rChoice == 1) {
                        r = "household";
                        break;
                    } else if (rChoice == 2) {
                        r = "collector";
                        break;
                    } else {
                        System.out.println("⚠️ Invalid choice!");
                    }
                }

                auth.register(new User(u, e, p, r, phone));
            }

            else if (choice == 2) {
                // -------- LOGIN --------
                System.out.print("Username: ");
                String u = sc.nextLine().trim();

                System.out.print("Password: ");
                String p = sc.nextLine();

                currentUser = auth.login(u, p);

                if (currentUser != null) {
                    String role = currentUser.getRole().toLowerCase();

                    while (true) {
                        System.out.println("\n======= MENU (" + role.toUpperCase() + ") =======");

                        if (role.equals("household")) {
                            System.out.println("1. Push Request");
                            System.out.println("2. View Requests (filter by material)");
                            System.out.println("3. Accept Request");
                            System.out.println("4. Add Collection Schedule");
                            System.out.println("5. View Schedule");
                            System.out.println("6. Logout");
                            System.out.print("Choose: ");

                            int ch = sc.nextInt();
                            sc.nextLine();

                            switch (ch) {
                                case 1:
                                    System.out.print("Material Category: ");
                                    String c = sc.nextLine();

                                    System.out.print("Location: ");
                                    String l = sc.nextLine();

                                    System.out.print("Estimated Value (₹): ");
                                    double v = sc.nextDouble();
                                    sc.nextLine();

                                    pickup.add(new PickupRequest(
                                            currentUser.getUsername(),
                                            c, l, v,
                                            currentUser.getPhone()
                                    ));
                                    break;

                                case 2:
                                    System.out.print("Enter material to filter (or 'all'): ");
                                    pickup.viewRequests(sc.nextLine());
                                    break;

                                case 3:
                                    System.out.print("Enter request ID to accept: ");
                                    pickup.acceptRequest(sc.nextInt());
                                    sc.nextLine();
                                    break;

                                case 4:
                                    System.out.print("Enter material for scheduling: ");
                                    schedule.addSchedule(currentUser.getUsername(), sc.nextLine());
                                    break;

                                case 5:
                                    schedule.showSchedules(currentUser.getUsername());
                                    break;

                                case 6:
                                    currentUser = null;
                                    break;

                                default:
                                    System.out.println("⚠️ Invalid choice!");
                            }
                        }

                        else if (role.equals("collector")) {
                            System.out.println("1. View Requests (filter by material)");
                            System.out.println("2. Accept Request");
                            System.out.println("3. Add Schedule");
                            System.out.println("4. View Schedule");
                            System.out.println("5. Logout");
                            System.out.print("Choose: ");

                            int ch = sc.nextInt();
                            sc.nextLine();

                            switch (ch) {
                                case 1:
                                    System.out.print("Enter material to filter (or 'all'): ");
                                    pickup.viewRequests(sc.nextLine());
                                    break;

                                case 2:
                                    System.out.print("Enter request ID to accept: ");
                                    pickup.acceptRequest(sc.nextInt());
                                    sc.nextLine();
                                    break;

                                case 3:
                                    System.out.print("Enter material for scheduling: ");
                                    schedule.addSchedule(currentUser.getUsername(), sc.nextLine());
                                    break;

                                case 4:
                                    schedule.showSchedules(currentUser.getUsername());
                                    break;

                                case 5:
                                    currentUser = null;
                                    break;
                            }
                        }

                        if (currentUser == null) break;
                    }
                }
            }

            else if (choice == 3) {
                System.out.println("👋 Exiting system...");
                break;
            }
        }
        sc.close();
    }

    // ✅ Password validation rule
    private static boolean isValidPassword(String password) {
        if (password.length() < 6) return false;
        boolean letter = false, digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return letter && digit;
    }
}