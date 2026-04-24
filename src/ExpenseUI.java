import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ExpenseUI {

    static final String URL = "jdbc:mysql://localhost:3306/expense_manager";
    static final String USER = "root";
    static final String PASSWORD = "root@123";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ExpenseUI::createUI);
    }

    static void createUI() {

        JFrame frame = new JFrame("Expense Manager");
        frame.setSize(900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🌑 DARK BACKGROUND
        frame.getContentPane().setBackground(new Color(30, 30, 30));
        frame.setLayout(new BorderLayout(10,10));

        // ===== TITLE =====
        JLabel title = new JLabel("Expense Manager Dashboard", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        frame.add(title, BorderLayout.NORTH);

        // ===== INPUT PANEL =====
        JPanel panel = new JPanel(new GridLayout(5,2,10,10));
        panel.setBackground(new Color(45,45,45));
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JTextField amount = createField();
        JTextField category = createField();
        JTextField desc = createField();
        JTextField date = createField();

        panel.add(createLabel("Amount"));
        panel.add(amount);
        panel.add(createLabel("Category"));
        panel.add(category);
        panel.add(createLabel("Description"));
        panel.add(desc);
        panel.add(createLabel("Date (YYYY-MM-DD)"));
        panel.add(date);

        JButton addBtn = createButton("Add Expense", new Color(0,150,136));
        JButton loadBtn = createButton("Load Data", new Color(33,150,243));

        panel.add(addBtn);
        panel.add(loadBtn);

        frame.add(panel, BorderLayout.WEST);

        // ===== TABLE =====
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID","Amount","Category","Description","Date"});

        JTable table = new JTable(model);
        table.setBackground(new Color(60,60,60));
        table.setForeground(Color.WHITE);
        table.setRowHeight(25);
        table.setGridColor(Color.GRAY);

        JScrollPane scroll = new JScrollPane(table);
        frame.add(scroll, BorderLayout.CENTER);

        // ===== ADD BUTTON =====
        addBtn.addActionListener(e -> {
            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO expenses (amount, category, description, date) VALUES (?, ?, ?, ?)"
                );

                ps.setDouble(1, Double.parseDouble(amount.getText()));
                ps.setString(2, category.getText());
                ps.setString(3, desc.getText());
                ps.setDate(4, Date.valueOf(date.getText()));

                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame, "✅ Added Successfully");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error: " + ex.getMessage());
            }
        });

        // ===== LOAD BUTTON =====
        loadBtn.addActionListener(e -> {
            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

                model.setRowCount(0);

                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM expenses");

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getDouble("amount"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getDate("date")
                    });
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Load Error");
            }
        });

        frame.setVisible(true);
    }

    // ===== STYLED COMPONENTS =====
    static JTextField createField() {
        JTextField field = new JTextField();
        field.setBackground(new Color(70,70,70));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        return field;
    }

    static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    static JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return btn;
    }
}