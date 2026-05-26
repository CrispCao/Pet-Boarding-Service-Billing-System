package com.socket;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * Pet Boarding Service Billing System
 * Function: Record pet boarding information, calculate boarding fees, generate receipts,
 *           and statistics total revenue and average boarding days
 * Author: [Your Name]
 * Student ID: [Your Student ID]
 * Course: PRO101 Programming Fundamentals
 * Assignment: Assessment 3
 */
class PetBoardingSystem extends JFrame {
    // Constant definitions - Boarding prices (tiered pricing based on pet type and days)
    private static final double DOG_PRICE_PER_DAY = 35.0;
    private static final double CAT_PRICE_PER_DAY = 25.0;
    private static final double SMALL_PET_PRICE_PER_DAY = 15.0;
    private static final double LONG_TERM_DISCOUNT_THRESHOLD = 7; // Discount for 7+ days
    private static final double LONG_TERM_DISCOUNT_RATE = 0.1; // 10% discount

    // ArrayList to store all boarding records
    private ArrayList<BoardingRecord> records;

    // GUI Components
    private JTextField petNameField;
    private JTextField ownerNameField;
    private JTextField daysField;
    private JComboBox<String> petTypeComboBox;
    private JTextArea resultArea;
    private JLabel totalRevenueLabel;
    private JLabel averageDaysLabel;

    /**
     * Boarding Record class - Stores information for a single boarding record
     */
    private class BoardingRecord {
        String petName;
        String ownerName;
        String petType;
        int days;
        double totalCost;

        public BoardingRecord(String petName, String ownerName, String petType, int days, double totalCost) {
            this.petName = petName;
            this.ownerName = ownerName;
            this.petType = petType;
            this.days = days;
            this.totalCost = totalCost;
        }
    }

    /**
     * Constructor - Initializes GUI and data
     */
    public PetBoardingSystem() {
        records = new ArrayList<>();
        initializeGUI();
    }

    /**
     * Initializes the graphical user interface
     */
    private void initializeGUI() {
        // Set window properties
        setTitle("Pet Boarding Service Billing System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create input panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Boarding Information Input"));

        // Add input components
        inputPanel.add(new JLabel("Pet Name:"));
        petNameField = new JTextField();
        inputPanel.add(petNameField);

        inputPanel.add(new JLabel("Owner Name:"));
        ownerNameField = new JTextField();
        inputPanel.add(ownerNameField);

        inputPanel.add(new JLabel("Pet Type:"));
        String[] petTypes = {"Dog", "Cat", "Small Pet (Hamster/Rabbit etc.)"};
        petTypeComboBox = new JComboBox<>(petTypes);
        inputPanel.add(petTypeComboBox);

        inputPanel.add(new JLabel("Boarding Days:"));
        daysField = new JTextField();
        inputPanel.add(daysField);

        // Add buttons
        JButton calculateButton = new JButton("Calculate Fee and Add Record");
        calculateButton.addActionListener(new CalculateButtonListener());
        inputPanel.add(calculateButton);

        JButton displayAllButton = new JButton("Display All Records");
        displayAllButton.addActionListener(new DisplayAllButtonListener());
        inputPanel.add(displayAllButton);

        // Create result display area
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Receipts and Records"));

        // Create statistics panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistics"));

        statsPanel.add(new JLabel("Total Revenue:"));
        totalRevenueLabel = new JLabel("$0.00");
        statsPanel.add(totalRevenueLabel);

        statsPanel.add(new JLabel("Average Boarding Days:"));
        averageDaysLabel = new JLabel("0.0 days");
        statsPanel.add(averageDaysLabel);

        // Add all panels to main panel
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(statsPanel, BorderLayout.SOUTH);

        // Add main panel to window
        add(mainPanel);
    }

    /**
     * Calculates the boarding fee
     * @param petType Type of pet
     * @param days Number of boarding days
     * @return Calculated total cost
     */
    private double calculateCost(String petType, int days) {
        double pricePerDay;
        double totalCost;

        // Determine daily price based on pet type
        if (petType.equals("Dog")) {
            pricePerDay = DOG_PRICE_PER_DAY;
        } else if (petType.equals("Cat")) {
            pricePerDay = CAT_PRICE_PER_DAY;
        } else {
            pricePerDay = SMALL_PET_PRICE_PER_DAY;
        }

        // Calculate base cost
        totalCost = pricePerDay * days;

        // Long-term boarding discount (demonstrates if-else statements)
        if (days >= LONG_TERM_DISCOUNT_THRESHOLD) {
            double discount = totalCost * LONG_TERM_DISCOUNT_RATE;
            totalCost -= discount;
            resultArea.append("Long-term boarding discount: -$" + String.format("%.2f", discount) + "\n");
        } else if (days >= 3) {
            resultArea.append("Tip: Boarding for 7+ days gets 10% discount!\n");
        } else {
            resultArea.append("Tip: Boarding for 3+ days gets discount prompt, 7+ days gets actual discount!\n");
        }

        return totalCost;
    }

    /**
     * Updates the statistics information
     */
    private void updateStatistics() {
        double totalRevenue = 0.0;
        int totalDays = 0;

        // Iterate through all records to calculate sums
        for (BoardingRecord record : records) {
            totalRevenue += record.totalCost;
            totalDays += record.days;
        }

        // Calculate average
        double averageDays = records.isEmpty() ? 0 : (double) totalDays / records.size();

        // Update label displays
        totalRevenueLabel.setText("$" + String.format("%.2f", totalRevenue));
        averageDaysLabel.setText(String.format("%.1f", averageDays) + " days");
    }

    /**
     * Action listener for the calculate button
     */
    private class CalculateButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Get input data
                String petName = petNameField.getText().trim();
                String ownerName = ownerNameField.getText().trim();
                String petType = (String) petTypeComboBox.getSelectedItem();
                int days = Integer.parseInt(daysField.getText().trim());

                // Input validation
                if (petName.isEmpty() || ownerName.isEmpty()) {
                    JOptionPane.showMessageDialog(PetBoardingSystem.this,
                            "Please fill in pet name and owner name!", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (days <= 0) {
                    JOptionPane.showMessageDialog(PetBoardingSystem.this,
                            "Boarding days must be greater than 0!", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Calculate fee
                resultArea.setText("");
                resultArea.append("====================================\n");
                resultArea.append("          PET BOARDING RECEIPT\n");
                resultArea.append("====================================\n");
                resultArea.append("Pet Name: " + petName + "\n");
                resultArea.append("Owner Name: " + ownerName + "\n");
                resultArea.append("Pet Type: " + petType + "\n");
                resultArea.append("Boarding Days: " + days + " days\n");
                resultArea.append("------------------------------------\n");

                double totalCost = calculateCost(petType, days);

                resultArea.append("------------------------------------\n");
                resultArea.append("Total Cost: $" + String.format("%.2f", totalCost) + "\n");
                resultArea.append("====================================\n\n");

                // Add record to ArrayList
                records.add(new BoardingRecord(petName, ownerName, petType, days, totalCost));

                // Update statistics
                updateStatistics();

                // Clear input fields
                petNameField.setText("");
                ownerNameField.setText("");
                daysField.setText("");
                petNameField.requestFocus();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(PetBoardingSystem.this,
                        "Please enter a valid number for boarding days!", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Action listener for the display all records button
     */
    private class DisplayAllButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (records.isEmpty()) {
                resultArea.setText("No boarding records available!");
                return;
            }

            resultArea.setText("");
            resultArea.append("====================================\n");
            resultArea.append("        ALL BOARDING RECORDS\n");
            resultArea.append("====================================\n\n");

            // Iterate and display all records
            for (int i = 0; i < records.size(); i++) {
                BoardingRecord record = records.get(i);
                resultArea.append("Record #" + (i + 1) + "\n");
                resultArea.append("Pet Name: " + record.petName + "\n");
                resultArea.append("Owner Name: " + record.ownerName + "\n");
                resultArea.append("Pet Type: " + record.petType + "\n");
                resultArea.append("Boarding Days: " + record.days + " days\n");
                resultArea.append("Cost: $" + String.format("%.2f", record.totalCost) + "\n");
                resultArea.append("------------------------------------\n");
            }

            // Display statistics
            resultArea.append("\n====================================\n");
            resultArea.append("          STATISTICS\n");
            resultArea.append("====================================\n");
            resultArea.append("Total Records: " + records.size() + "\n");
            resultArea.append("Total Revenue: " + totalRevenueLabel.getText() + "\n");
            resultArea.append("Average Boarding Days: " + averageDaysLabel.getText() + "\n");
            resultArea.append("====================================\n");
        }
    }

    /**
     * Main method - Program entry point
     */
    public static void main(String[] args) {
        // Run GUI in Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new PetBoardingSystem().setVisible(true);
            }
        });
    }
}