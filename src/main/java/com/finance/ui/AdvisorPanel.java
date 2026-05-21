package com.finance.ui;

import com.finance.service.AIChatService;
import com.finance.service.StockService;
import com.finance.service.StockService.StockData;
import com.finance.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class AdvisorPanel extends JPanel {
    private AIChatService chatService;
    private StockService stockService;
    private User currentUser;

    // UI Components
    private JTextArea chatArea;
    private JTextField inputField;
    private JTable stockTable;
    private DefaultTableModel stockModel;
    private JLabel statusLabel;

    public AdvisorPanel(User user) {
        this.currentUser = user;
        this.chatService = com.finance.util.SpringContext.getBean(AIChatService.class);
        this.stockService = com.finance.util.SpringContext.getBean(StockService.class);

        setLayout(new BorderLayout());

        // Split Pane: Chat on Left, Stocks on Right
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createChatPanel(), createStockPanel());
        splitPane.setDividerLocation(400); // Initial divider position
        splitPane.setResizeWeight(0.4);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("AI Financial Advisor"));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.append("AI: Hello " + currentUser.getName()
                + "! I am your personal financial advisor. Ask me anything about your finances or market trends.\n\n");

        JScrollPane scrollPane = new JScrollPane(chatArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton sendButton = new JButton("Send");

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        panel.add(inputPanel, BorderLayout.SOUTH);

        // Actions
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        return panel;
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty())
            return;

        chatArea.append("You: " + text + "\n");
        inputField.setText("");

        // Process in background if complex, but for now simple
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                return chatService.generateResponse(currentUser.getUserId(), text);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    chatArea.append("AI: " + response + "\n\n");
                    chatArea.setCaretPosition(chatArea.getDocument().getLength());
                } catch (Exception e) {
                    chatArea.append("AI: Sorry, I encountered an error.\n\n");
                }
            }
        };
        worker.execute();
    }

    private JPanel createStockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Real-Time Market Data"));

        // Table
        String[] columns = { "Symbol", "Price", "Change", "% Change" };
        stockModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        stockTable = new JTable(stockModel);
        stockTable.setRowHeight(30);
        stockTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        stockTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Custom Renderer for colors
        stockTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (column == 2 || column == 3) {
                    String valStr = value.toString().replace("%", "");
                    try {
                        double val = Double.parseDouble(valStr);
                        if (val > 0)
                            c.setForeground(new Color(0, 200, 0)); // Green
                        else if (val < 0)
                            c.setForeground(Color.RED);
                        else
                            c.setForeground(table.getForeground());
                    } catch (NumberFormatException e) {
                        c.setForeground(table.getForeground());
                    }
                } else {
                    c.setForeground(table.getForeground());
                }
                return c;
            }
        });

        panel.add(new JScrollPane(stockTable), BorderLayout.CENTER);

        // Controls
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh Data");
        statusLabel = new JLabel("Last updated: Never");

        controlPanel.add(statusLabel);
        controlPanel.add(refreshButton);
        panel.add(controlPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadStockData());

        // Initial Load
        loadStockData();

        return panel;
    }

    private void loadStockData() {
        statusLabel.setText("Updating...");
        stockModel.setRowCount(0);

        SwingWorker<List<StockData>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<StockData> doInBackground() {
                // Fetch hardcoded list of 'Best Stocks'
                StockService service = new StockService();
                String[] symbols = { "RELIANCE.NS", "TCS.NS", "HDFCBANK.NS", "INFY.NS", "ICICIBANK.NS", "SBIN.NS",
                        "BHARTIARTL.NS", "ITC.NS", "KOTAKBANK.NS", "LT.NS" };
                java.util.List<StockData> data = new java.util.ArrayList<>();
                for (String s : symbols) {
                    StockData sd = service.fetchStockData(s);
                    if (sd != null)
                        data.add(sd);
                }
                return data;
            }

            @Override
            protected void done() {
                try {
                    List<StockData> data = get();
                    for (StockData stock : data) {
                        stockModel.addRow(new Object[] {
                                stock.symbol,
                                String.format("%.2f %s", stock.price, stock.currency),
                                String.format("%.2f", stock.change),
                                String.format("%.2f%%", stock.changePercent)
                        });
                    }
                    statusLabel.setText("Last updated: " + java.time.LocalTime.now().toString());
                } catch (Exception e) {
                    statusLabel.setText("Error updating data");
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
