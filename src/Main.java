import java.sql.*;
import java.util.Scanner;

class ExpenseManager {

    static final String URL = "jdbc:mysql://localhost:3306/expense_manager";
    static final String USER = "root";
    static final String PASSWORD = "root@123";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            Statement st = con.createStatement();

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS expenses (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY," +
                            "amount DOUBLE," +
                            "category VARCHAR(50)," +
                            "description VARCHAR(100)," +
                            "date DATE)"
            );

            while (true) {
                try {
                    System.out.println("\n==== EXPENSE MANAGER ====");
                    System.out.println("1. Add Expense");
                    System.out.println("2. View Today");
                    System.out.println("3. View Monthly Total");
                    System.out.println("4. View All");
                    System.out.println("5. View By Date");
                    System.out.println("6. Category Analysis");
                    System.out.println("7. Delete Expense");
                    System.out.println("8. Exit");
                    System.out.print("Choose: ");

                    int choice = Integer.parseInt(sc.nextLine());

                    switch (choice) {
                        case 1: addExpense(sc, con); break;
                        case 2: viewToday(st); break;
                        case 3: viewMonthly(st); break;
                        case 4: viewAll(st); break;
                        case 5: viewByDate(sc, con); break;
                        case 6: categoryAnalysis(st); break;
                        case 7: deleteExpense(sc, con); break;
                        case 8: return;
                        default: System.out.println("Invalid choice!");
                    }

                } catch (Exception e) {
                    System.out.println("❌ Invalid input!");
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ DB Connection Failed!");
            e.printStackTrace();
        }
    }

    // ================= ADD =================
    static void addExpense(Scanner sc, Connection con) {
        try {
            System.out.print("Amount: ");
            double amount = Double.parseDouble(sc.nextLine());

            System.out.print("Category: ");
            String category = sc.nextLine();

            System.out.print("Description: ");
            String desc = sc.nextLine();

            System.out.print("Date (YYYY-MM-DD): ");
            Date date = Date.valueOf(sc.nextLine());

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO expenses VALUES (NULL, ?, ?, ?, ?)"
            );

            ps.setDouble(1, amount);
            ps.setString(2, category);
            ps.setString(3, desc);
            ps.setDate(4, date);

            ps.executeUpdate();
            System.out.println("✅ Added!");

        } catch (Exception e) {
            System.out.println("❌ Invalid input!");
        }
    }

    // ================= TODAY =================
    static void viewToday(Statement st) throws SQLException {
        ResultSet rs = st.executeQuery("SELECT * FROM expenses WHERE date = CURDATE()");
        print(rs, "Today's Expenses");
    }

    // ================= MONTH =================
    static void viewMonthly(Statement st) throws SQLException {
        ResultSet rs = st.executeQuery(
                "SELECT IFNULL(SUM(amount),0) AS total FROM expenses " +
                        "WHERE MONTH(date)=MONTH(CURDATE()) AND YEAR(date)=YEAR(CURDATE())"
        );

        if (rs.next()) {
            System.out.println("Total this month: " + rs.getDouble("total"));
        }
    }

    // ================= ALL =================
    static void viewAll(Statement st) throws SQLException {
        ResultSet rs = st.executeQuery("SELECT * FROM expenses");
        print(rs, "All Expenses");
    }

    // ================= DATE =================
    static void viewByDate(Scanner sc, Connection con) throws SQLException {
        System.out.print("Enter date: ");
        String date = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM expenses WHERE date=?"
        );
        ps.setDate(1, Date.valueOf(date));

        ResultSet rs = ps.executeQuery();
        print(rs, "Expenses on " + date);
    }

    // ================= CATEGORY =================
    static void categoryAnalysis(Statement st) throws SQLException {
        ResultSet rs = st.executeQuery(
                "SELECT category, SUM(amount) AS total FROM expenses GROUP BY category"
        );

        System.out.println("\n--- Category Analysis ---");

        while (rs.next()) {
            System.out.println(
                    rs.getString("category") + " → " +
                            rs.getDouble("total")
            );
        }
    }

    // ================= DELETE =================
    static void deleteExpense(Scanner sc, Connection con) throws SQLException {
        System.out.print("Enter ID to delete: ");
        int id = Integer.parseInt(sc.nextLine());

        PreparedStatement ps = con.prepareStatement(
                "DELETE FROM expenses WHERE id=?"
        );
        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0) System.out.println("✅ Deleted!");
        else System.out.println("❌ ID not found!");
    }

    // ================= PRINT =================
    static void print(ResultSet rs, String title) throws SQLException {
        System.out.println("\n--- " + title + " ---");

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.println(
                    rs.getInt("id") + " | " +
                            rs.getDouble("amount") + " | " +
                            rs.getString("category") + " | " +
                            rs.getString("description") + " | " +
                            rs.getDate("date")
            );
        }

        if (!found) System.out.println("No data found.");
    }
}