
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BillingFrame extends JFrame {

    private JTextField orderIdField;
    private JComboBox<String> paymentMethod;
    private JTextArea billArea;
    private JTable table;
    private DefaultTableModel model;

    public BillingFrame() {

        setTitle("Cafe Management - Billing");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(45, 35, 30));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("BILLING & PAYMENTS", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        main.add(heading, BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout());
        top.setBackground(new Color(45, 35, 30));

        JLabel orderLabel = new JLabel("Order ID:");
        orderLabel.setForeground(Color.WHITE);

        orderIdField = new JTextField(8);

        paymentMethod = new JComboBox<>(
            new String[]{"Cash", "Card", "UPI"}
        );

        JButton billButton = new JButton("GENERATE BILL");
        JButton payButton = new JButton("PAY NOW");
        JButton refreshButton = new JButton("REFRESH");
        JButton backButton = new JButton("BACK");

        top.add(orderLabel);
        top.add(orderIdField);
        top.add(paymentMethod);
        top.add(billButton);
        top.add(payButton);
        top.add(refreshButton);
        top.add(backButton);

        main.add(top, BorderLayout.CENTER);

        billArea = new JTextArea();
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        billArea.setText("Select an Order ID and click GENERATE BILL.");

        JScrollPane billScroll = new JScrollPane(billArea);

        String[] columns = {
            "Payment ID", "Order ID", "Date",
            "Amount", "Method", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            billScroll,
            new JScrollPane(table)
        );

        split.setResizeWeight(0.5);

        main.add(split, BorderLayout.SOUTH);

        billButton.addActionListener(e -> generateBill());
        payButton.addActionListener(e -> makePayment());
        refreshButton.addActionListener(e -> loadPayments());
        backButton.addActionListener(e -> dispose());

        add(main);
        loadPayments();
        setVisible(true);
    }

    private int getOrderId() {
        try {
            int id = Integer.parseInt(orderIdField.getText().trim());

            if (id <= 0) throw new NumberFormatException();

            return id;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid Order ID."
            );
            return -1;
        }
    }

    private void generateBill() {

        int orderId = getOrderId();
        if (orderId == -1) return;

        String orderSql =
            "SELECT o.*, c.customer_name, s.staff_name " +
            "FROM cafe_orders o " +
            "LEFT JOIN customers c ON o.customer_id=c.customer_id " +
            "LEFT JOIN staff s ON o.staff_id=s.staff_id " +
            "WHERE o.order_id=?";

        String itemsSql =
            "SELECT m.item_name, oi.quantity, oi.price, oi.subtotal " +
            "FROM order_items oi " +
            "JOIN menu_items m ON oi.item_id=m.item_id " +
            "WHERE oi.order_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(orderSql)) {

                ps.setInt(1, orderId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(
                            this, "Order not found."
                        );
                        return;
                    }

                    StringBuilder bill = new StringBuilder();

                    bill.append("          CAFE MANAGEMENT SYSTEM\n");
                    bill.append("========================================\n");
                    bill.append("Order ID: ").append(orderId).append("\n");
                    bill.append("Customer: ").append(rs.getString("customer_name")).append("\n");
                    bill.append("Staff: ").append(rs.getString("staff_name")).append("\n");
                    bill.append("Date: ").append(rs.getTimestamp("order_date")).append("\n");
                    bill.append("----------------------------------------\n");
                    bill.append(String.format(
                        "%-18s %5s %8s %9s%n",
                        "Item", "Qty", "Price", "Subtotal"
                    ));

                    try (PreparedStatement itemPs =
                             con.prepareStatement(itemsSql)) {

                        itemPs.setInt(1, orderId);

                        try (ResultSet itemRs = itemPs.executeQuery()) {

                            while (itemRs.next()) {
                                bill.append(String.format(
                                    "%-18s %5d %8.2f %9.2f%n",
                                    itemRs.getString("item_name"),
                                    itemRs.getInt("quantity"),
                                    itemRs.getDouble("price"),
                                    itemRs.getDouble("subtotal")
                                ));
                            }
                        }
                    }

                    bill.append("----------------------------------------\n");
                    bill.append(String.format(
                        "TOTAL AMOUNT: Rs. %.2f%n",
                        rs.getDouble("total_amount")
                    ));
                    bill.append("========================================\n");
                    bill.append("             THANK YOU!\n");

                    billArea.setText(bill.toString());
                }
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void makePayment() {

        int orderId = getOrderId();
        if (orderId == -1) return;

        String checkSql =
            "SELECT total_amount, order_status FROM cafe_orders WHERE order_id=?";

        String paymentCheck =
            "SELECT COUNT(*) FROM payments WHERE order_id=? AND payment_status='Paid'";

        String insertSql =
            "INSERT INTO payments (order_id, amount, payment_method, payment_status) " +
            "VALUES (?, ?, ?, 'Paid')";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            con.setAutoCommit(false);

            try {
                double amount;
                String status;

                try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Order not found.");
                        }

                        amount = rs.getDouble("total_amount");
                        status = rs.getString("order_status");
                    }
                }

                if ("Cancelled".equalsIgnoreCase(status)) {
                    throw new SQLException("Cannot pay for a cancelled order.");
                }

                try (PreparedStatement ps = con.prepareStatement(paymentCheck)) {
                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) > 0) {
                            throw new SQLException("This order is already paid.");
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, orderId);
                    ps.setDouble(2, amount);
                    ps.setString(3, paymentMethod.getSelectedItem().toString());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE cafe_orders SET order_status='Completed' WHERE order_id=?")) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }

                con.commit();

                JOptionPane.showMessageDialog(
                    this, "Payment successful! Amount: Rs. " + amount
                );

                generateBill();
                loadPayments();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void loadPayments() {

        model.setRowCount(0);

        String sql = "SELECT * FROM payments ORDER BY payment_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("payment_id"),
                    rs.getInt("order_id"),
                    rs.getTimestamp("payment_date"),
                    rs.getDouble("amount"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status")
                });
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Billing Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
