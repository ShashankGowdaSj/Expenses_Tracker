import java.io.*;
import java.net.*;
import java.sql.*;

public class Server {

    static final String URL = "jdbc:mysql://localhost:3306/expense_manager";
    static final String USER = "root";
    static final String PASSWORD = "root@123";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            ServerSocket server = new ServerSocket(8080);
            System.out.println("✅ Server running on http://localhost:8080");

            while (true) {
                Socket socket = server.accept();

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                OutputStream out = socket.getOutputStream();

                String request = in.readLine();
                if (request == null) continue;

                System.out.println("Request: " + request);

                if (request.startsWith("GET /expenses")) {
                    handleGetExpenses(out);
                }
                else if (request.startsWith("GET /add")) {
                    handleAdd(request, out);
                }
                else {
                    sendResponse(out, "{\"message\":\"Server is running\"}");
                }

                socket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= GET ALL =================
    static void handleGetExpenses(OutputStream out) throws Exception {

        Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM expenses");

        String json = "[";

        while (rs.next()) {
            json += String.format(
                    "{\"id\":%d,\"amount\":%.2f,\"category\":\"%s\",\"description\":\"%s\",\"date\":\"%s\"},",
                    rs.getInt("id"),
                    rs.getDouble("amount"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getDate("date")
            );
        }

        if (json.endsWith(",")) json = json.substring(0, json.length() - 1);
        json += "]";

        sendResponse(out, json);
    }

    // ================= ADD =================
    static void handleAdd(String request, OutputStream out) throws Exception {

        String query = request.split(" ")[1];

        if (!query.contains("?")) {
            sendResponse(out, "{\"error\":\"Missing parameters\"}");
            return;
        }

        String params = query.split("\\?")[1];
        String[] p = params.split("&");

        String amount = p[0].split("=")[1];
        String category = p[1].split("=")[1];
        String desc = p[2].split("=")[1];
        String date = p[3].split("=")[1];

        Connection con = DriverManager.getConnection(URL, USER, PASSWORD);

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO expenses (amount, category, description, date) VALUES (?, ?, ?, ?)"
        );

        ps.setDouble(1, Double.parseDouble(amount));
        ps.setString(2, category);
        ps.setString(3, desc);
        ps.setDate(4, Date.valueOf(date));

        ps.executeUpdate();

        sendResponse(out, "{\"message\":\"Added successfully\"}");
    }

    // ================= RESPONSE =================
    static void sendResponse(OutputStream out, String body) throws Exception {

        byte[] bodyBytes = body.getBytes("UTF-8");

        String response =
                "HTTP/1.1 200 OK\r\n" +
                "Content-Type: application/json\r\n" +
                "Access-Control-Allow-Origin: *\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        out.write(response.getBytes("UTF-8"));
        out.write(bodyBytes);
        out.flush();
        out.close();
    }
}