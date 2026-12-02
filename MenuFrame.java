
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MenuFrame extends JFrame {

    private JTextField nameField, categoryField, priceField, descriptionField;
    private JTable table;
    private DefaultTableModel model;

    public MenuFrame() {

        setTitle("Cafe Management - Menu");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(45, 35, 30));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("MENU MANAGEMENT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        main.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(new Color(45, 35, 30));

        nameField = new JTextField();
        categoryField = new JTextField();
        priceField = new JTextField();
        descriptionField = new JTextField();

        addField(form, "Item Name:", nameField);
        addField(form, "Category ID:", categoryField);
        addField(form, "Price:", priceField);
        addField(form, "Description:", descriptionField);

        String[] columns = {
            "ID", "Item Name", "Category ID", "Price", "Description"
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

        JButton addButton = new JButton("ADD ITEM");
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

        addButton.addActionListener(e -> addItem());
        updateButton.addActionListener(e -> updateItem());
        deleteButton.addActionListener(e -> deleteItem());
        refreshButton.addActionListener(e -> loadItems());

        backButton.addActionListener(e -> dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();

                nameField.setText(model.getValueAt(row, 1).toString());
                categoryField.setText(model.getValueAt(row, 2).toString());
                priceField.setText(model.getValueAt(row, 3).toString());
                descriptionField.setText(model.getValueAt(row, 4).toString());
            }
        });

        add(main);
        loadItems();
        setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        JLabel text = new JLabel(label);
        text.setForeground(Color.WHITE);
        panel.add(text);
        panel.add(field);
    }

    private void loadItems() {

        model.setRowCount(0);

        String sql = "SELECT item_id, item_name, category_id, price, description FROM menu_items";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getInt("category_id"),
                    rs.getDouble("price"),
                    rs.getString("description")
                });
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void addItem() {

        if (!validateFields()) return;

        String sql = "INSERT INTO menu_items (item_name, category_id, price, description) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setInt(2, Integer.parseInt(categoryField.getText().trim()));
            ps.setDouble(3, Double.parseDouble(priceField.getText().trim()));
            ps.setString(4, descriptionField.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Menu item added successfully!");
            clearFields();
            loadItems();

        } catch (SQLException | NumberFormatException ex) {
            showError(ex);
        }
    }

    private void updateItem() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to update.");
            return;
        }

        if (!validateFields()) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "UPDATE menu_items SET item_name=?, category_id=?, price=?, description=? WHERE item_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setInt(2, Integer.parseInt(categoryField.getText().trim()));
            ps.setDouble(3, Double.parseDouble(priceField.getText().trim()));
            ps.setString(4, descriptionField.getText().trim());
            ps.setInt(5, id);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Menu item updated successfully!");
            clearFields();
            loadItems();

        } catch (SQLException | NumberFormatException ex) {
            showError(ex);
        }
    }

    private void deleteItem() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this item?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM menu_items WHERE item_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Menu item deleted!");
            clearFields();
            loadItems();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private boolean validateFields() {

        if (nameField.getText().trim().isEmpty()
                || categoryField.getText().trim().isEmpty()
                || priceField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill all required fields.");
            return false;
        }

        try {
            int categoryId = Integer.parseInt(categoryField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            if (categoryId <= 0 || price <= 0) {
                JOptionPane.showMessageDialog(this, "Category ID and price must be positive.");
                return false;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid category ID and price.");
            return false;
        }

        return true;
    }

    private void clearFields() {
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        descriptionField.setText("");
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
