package code_alpha_project;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class GUIStockPlatform extends JFrame {
    private double cash = 10000.0;
    private HashMap<String, Integer> portfolio = new HashMap<>();
    private HashMap<String, Double> market = new HashMap<>();
    private JTextArea dashboard;

    public GUIStockPlatform() {
        market.put("AAPL", 150.0);
        market.put("GOOGL", 2800.0);
        market.put("TSLA", 700.0);

        setTitle("Stock Trading Platform");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        dashboard = new JTextArea();
        dashboard.setEditable(false);
        dashboard.setFont(new Font("Monospaced", Font.PLAIN, 14));
        updateDashboard();
        add(new JScrollPane(dashboard), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        JButton buyBtn = new JButton("Buy Stock");
        JButton sellBtn = new JButton("Sell Stock");
        panel.add(buyBtn);
        panel.add(sellBtn);
        add(panel, BorderLayout.SOUTH);

        buyBtn.addActionListener(e -> processTrade(true));
        sellBtn.addActionListener(e -> processTrade(false));
    }

    private void processTrade(boolean isBuy) {
        String symbol = JOptionPane.showInputDialog(this, "Enter Stock Symbol (AAPL, GOOGL, TSLA):");
        if (symbol == null) return;
        symbol = symbol.toUpperCase();

        if (!market.containsKey(symbol)) {
            JOptionPane.showMessageDialog(this, "Stock not found in market.");
            return;
        }

        String qtyStr = JOptionPane.showInputDialog(this, "Enter Quantity:");
        try {
            int qty = Integer.parseInt(qtyStr);
            double price = market.get(symbol);
            double total = qty * price;

            if (isBuy) {
                if (cash >= total) {
                    cash -= total;
                    portfolio.put(symbol, portfolio.getOrDefault(symbol, 0) + qty);
                    JOptionPane.showMessageDialog(this, "Bought " + qty + " shares of " + symbol);
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient cash!");
                }
            } else {
                if (portfolio.getOrDefault(symbol, 0) >= qty) {
                    cash += total;
                    portfolio.put(symbol, portfolio.get(symbol) - qty);
                    if (portfolio.get(symbol) == 0) portfolio.remove(symbol);
                    JOptionPane.showMessageDialog(this, "Sold " + qty + " shares of " + symbol);
                } else {
                    JOptionPane.showMessageDialog(this, "Not enough shares to sell.");
                }
            }
            updateDashboard();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.");
        }
    }

    private void updateDashboard() {
        StringBuilder sb = new StringBuilder("=== MARKET DATA ===\n");
        market.forEach((k, v) -> sb.append(k).append(": $").append(v).append("\n"));
        
        sb.append("\n=== YOUR PORTFOLIO ===\n");
        sb.append(String.format("Cash Balance: $%.2f\n", cash));
        double totalValue = cash;
        for (Map.Entry<String, Integer> entry : portfolio.entrySet()) {
            double val = entry.getValue() * market.get(entry.getKey());
            sb.append(String.format("%s: %d shares ($%.2f)\n", entry.getKey(), entry.getValue(), val));
            totalValue += val;
        }
        sb.append(String.format("\nTotal Portfolio Value: $%.2f", totalValue));
        dashboard.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUIStockPlatform().setVisible(true));
    }
}