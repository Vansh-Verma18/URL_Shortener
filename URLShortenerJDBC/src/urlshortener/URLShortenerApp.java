package urlshortener;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.time.LocalDateTime;



public class URLShortenerApp {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/url_db";
    private static final String USER = "root";
    private static final String PASS = "spiderman@123";

    // Generate Short Code
    private static String generateShortCode() {
        return Long.toHexString(System.currentTimeMillis()).substring(6);
    }

    private static String shortenURL(String longUrl) {
        String code = generateShortCode();
        LocalDateTime expiry = LocalDateTime.now().plusDays(7);

        String sql = "INSERT INTO urls (long_url, short_code, created_at, expiry, clicks) VALUES (?, ?, NOW(), ?, 0)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, longUrl);
            ps.setString(2, code);
            ps.setTimestamp(3, Timestamp.valueOf(expiry)); // <-- changed
            ps.executeUpdate();

            return "Short URL: " + code;

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }


    // Fetch Original URL + Expiry + Click Count
    private static String getOriginal(String code) {
        String sql = "SELECT long_url, expiry, clicks FROM urls WHERE short_code = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String longUrl = rs.getString("long_url");
                Timestamp ts = rs.getTimestamp("expiry");
                LocalDateTime expiry = (ts != null) ? ts.toLocalDateTime() : null;
                int clicks = rs.getInt("clicks");

                // Check Expiry
                if (expiry != null && LocalDateTime.now().isAfter(expiry)) {
                    return "❌ URL Expired!";
                }

                // Update Click Count
                String update = "UPDATE urls SET clicks = clicks + 1 WHERE short_code = ?";
                try (PreparedStatement ps2 = conn.prepareStatement(update)) {
                    ps2.setString(1, code);
                    ps2.executeUpdate();
                }

                return "URL: " + longUrl + "\nClicks: " + (clicks + 1);
            }

            return "❌ Short Code Not Found!";

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // GUI
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("URL Shortener (JDBC)");
            frame.setSize(420, 350);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(null);

            JLabel l1 = new JLabel("Enter Long URL:");
            l1.setBounds(20, 20, 150, 25);
            frame.add(l1);

            JTextField longUrlField = new JTextField();
            longUrlField.setBounds(20, 50, 360, 25);
            frame.add(longUrlField);

            JButton shortenBtn = new JButton("Shorten URL");
            shortenBtn.setBounds(130, 85, 150, 30);
            frame.add(shortenBtn);

            JTextArea output = new JTextArea();
            output.setBounds(20, 130, 360, 70);
            output.setEditable(false);
            frame.add(output);

            JLabel l2 = new JLabel("Enter Short Code:");
            l2.setBounds(20, 210, 150, 25);
            frame.add(l2);

            JTextField codeField = new JTextField();
            codeField.setBounds(20, 240, 360, 25);
            frame.add(codeField);

            JButton fetchBtn = new JButton("Get Original URL");
            fetchBtn.setBounds(110, 275, 180, 30);
            frame.add(fetchBtn);

            // Shorten Button
            shortenBtn.addActionListener(e -> {
                String longUrl = longUrlField.getText().trim();
                if (longUrl.isEmpty()) {
                    output.setText("Please enter a URL!");
                } else {
                    output.setText(shortenURL(longUrl));
                }
            });

            // Fetch Button
            fetchBtn.addActionListener(e -> {
                String code = codeField.getText().trim();
                if (code.isEmpty()) {
                    output.setText("Please enter a short code!");
                } else {
                    output.setText(getOriginal(code));
                }
            });

            frame.setVisible(true);
        });
    }
}
