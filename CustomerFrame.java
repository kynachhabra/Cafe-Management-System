
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CustomerFrame extends JFrame {

    private JTextField nameField, phoneField, emailField, addressField;
    private JTable table;
    private DefaultTableModel model;

    public CustomerFrame() {

        setTitle("Cafe Management - Customer Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(45, 35, 30));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("CUSTOMER MANAGEMENT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        main.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(new Color(45, 35, 30));

        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();

        addField(form, "Customer Name:", nameField);
        addField(form, "Phone:", phoneField);
        addField(form, "Email:", emailField);
        addField(form, "Address:", addressField);

        String[] columns = {
            "ID", "Name", "Phone", "Email", "Address"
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

        JButton addButton = new JButton("ADD CUSTOMER");
        JButton updateButton = new JButton("UPDATE");
        JButton deleteButton = new JButton("DELETE");
        JButton refreshButton = new JButton("REFRESH");
        JButton backButton = new JButton("BACK");

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        main.add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        refreshButton.addActionListener(e -> loadCustomers());
        backButton.addActionListener(e -> dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();

                nameField.setText(model.getValueAt(row, 1).toString());
                phoneField.setText(model.getValueAt(row, 2).toString());
                emailField.setText(model.getValueAt(row, 3).toString());
                addressField.setText(model.getValueAt(row, 4).toString());
            }
        });

        add(main);
        loadCustomers();
        setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        JLabel text = new JLabel(label);
        text.setForeground(Color.WHITE);
        panel.add(text);
        panel.add(field);
    }

    private void loadCustomers() {

        model.setRowCount(0);

        String sql = "SELECT * FROM customers";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("customer_id"),
                    rs.getString("customer_name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("address")
                });
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void addCustomer() {

        if (!validateFields()) return;

        String sql = "INSERT INTO customers (customer_name, phone, email, address) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, emailField.getText().trim());
            ps.setString(4, addressField.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer added successfully!");
            clearFields();
            loadCustomers();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void updateCustomer() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer to update.");
            return;
        }

        if (!validateFields()) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "UPDATE customers SET customer_name=?, phone=?, email=?, address=? WHERE customer_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, emailField.getText().trim());
            ps.setString(4, addressField.getText().trim());
            ps.setInt(5, id);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer updated successfully!");
            clearFields();
            loadCustomers();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteCustomer() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this customer?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM customers WHERE customer_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
            clearFields();
            loadCustomers();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private boolean validateFields() {

        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name is required.");
            return false;
        }

        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (!phone.isEmpty() && !phone.matches("[0-9]{10,15}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid phone number (10-15 digits).");
            return false;
        }

        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.");
            return false;
        }

        return true;
    }

    private void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        table.clearSelection();
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            "Error: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
