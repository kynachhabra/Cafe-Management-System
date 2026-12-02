
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class OrderFrame extends JFrame {

    private JTextField customerIdField, staffIdField, itemIdField, quantityField;
    private JTable table;
    private DefaultTableModel model;

    public OrderFrame() {

        setTitle("Cafe Management - Order Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(45, 35, 30));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("ORDER MANAGEMENT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        main.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(new Color(45, 35, 30));

        customerIdField = new JTextField();
        staffIdField = new JTextField();
        itemIdField = new JTextField();
        quantityField = new JTextField();

        addField(form, "Customer ID:", customerIdField);
        addField(form, "Staff ID:", staffIdField);
        addField(form, "Menu Item ID:", itemIdField);
        addField(form, "Quantity:", quantityField);

        String[] columns = {
            "Order ID", "Customer ID", "Staff ID",
            "Date", "Total Amount", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        JScrollPane scroll = new JScrollPane(table);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(new Color(45, 35, 30));
        center.add(form, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setBackground(new Color(45, 35, 30));

        JButton createButton = new JButton("CREATE ORDER");
        JButton refreshButton = new JButton("REFRESH");
        JButton backButton = new JButton("BACK");

        buttons.add(createButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        main.add(buttons, BorderLayout.SOUTH);

        createButton.addActionListener(e -> createOrder());
        refreshButton.addActionListener(e -> loadOrders());
        backButton.addActionListener(e -> dispose());

        add(main);
        loadOrders();
        setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        JLabel text = new JLabel(label);
        text.setForeground(Color.WHITE);
        panel.add(text);
        panel.add(field);
    }

    private void createOrder() {

        try {
            int customerId = Integer.parseInt(customerIdField.getText().trim());
            int staffId = Integer.parseInt(staffIdField.getText().trim());
            int itemId = Integer.parseInt(itemIdField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());

            if (customerId <= 0 || staffId <= 0 ||
                itemId <= 0 || quantity <= 0) {
                JOptionPane.showMessageDialog(
                    this, "All IDs and quantity must be positive."
                );
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) return;

                con.setAutoCommit(false);

                try {
                    double price;

                    String itemSql =
                        "SELECT price FROM menu_items WHERE item_id=? AND availability=TRUE";

                    try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                        ps.setInt(1, itemId);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Menu item not found or unavailable.");
                            }
                            price = rs.getDouble("price");
                        }
                    }

                    double total = price * quantity;

                    String orderSql =
                        "INSERT INTO cafe_orders (customer_id, staff_id, total_amount) VALUES (?, ?, ?)";

                    int orderId;

                    try (PreparedStatement ps = con.prepareStatement(
                            orderSql, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setInt(1, customerId);
                        ps.setInt(2, staffId);
                        ps.setDouble(3, total);

                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("Could not create order ID.");
                            }
                            orderId = keys.getInt(1);
                        }
                    }

                    String itemSqlInsert =
                        "INSERT INTO order_items (order_id, item_id, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?)";

                    try (PreparedStatement ps = con.prepareStatement(itemSqlInsert)) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, itemId);
                        ps.setInt(3, quantity);
                        ps.setDouble(4, price);
                        ps.setDouble(5, total);
                        ps.executeUpdate();
                    }

                    con.commit();

                    JOptionPane.showMessageDialog(
                        this,
                        "Order created successfully!\nOrder ID: " +
                        orderId + "\nTotal: Rs. " + total
                    );

                    clearFields();
                    loadOrders();

                } catch (SQLException ex) {
                    con.rollback();
                    throw ex;
                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Please enter valid numeric IDs and quantity."
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Order Error: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadOrders() {

        model.setRowCount(0);

        String sql = "SELECT * FROM cafe_orders ORDER BY order_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("order_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("staff_id"),
                    rs.getTimestamp("order_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("order_status")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        customerIdField.setText("");
        staffIdField.setText("");
        itemIdField.setText("");
        quantityField.setText("");
    }
}
