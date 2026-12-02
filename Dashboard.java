
import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Cafe Management System - Dashboard");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(new Color(75, 45, 30));
        header.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));

        JLabel title = new JLabel("CAFE MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        header.add(title);

        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 2, 20, 20));
        center.setBackground(new Color(245, 235, 220));
        center.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));

        JButton menuButton = createButton("Manage Menu");
        JButton customerButton = createButton("Manage Customers");
        JButton orderButton = createButton("Manage Orders");
        JButton billingButton = createButton("Billing");

        center.add(menuButton);
        center.add(customerButton);
        center.add(orderButton);
        center.add(billingButton);

        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(245, 235, 220));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        bottom.add(logoutButton);
        add(bottom, BorderLayout.SOUTH);

        menuButton.addActionListener(e -> new MenuFrame());
        customerButton.addActionListener(e -> new CustomerFrame());
        orderButton.addActionListener(e -> new OrderFrame());
        billingButton.addActionListener(e -> new BillingFrame());

        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBackground(new Color(110, 65, 40));
        button.setForeground(new Color(75, 45, 30));
        button.setFocusPainted(false);
        return button;
    }
}
