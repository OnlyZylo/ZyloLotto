package net.onlyzylo.zylolotto.database;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import net.onlyzylo.zylolotto.ZyloLotto;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class DatabaseManager {
    private final ZyloLotto plugin;
    private Connection connection;

    public DatabaseManager(ZyloLotto plugin) {
        this.plugin = plugin;
        setupDatabase();
        loadCurrentPot();
    }

    public void setupDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + plugin.getDataFolder() + "/lotto.db");
            Statement stmt = connection.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS lastwin (id INTEGER PRIMARY KEY AUTOINCREMENT, numbers VARCHAR(5), date VARCHAR(20))");
            stmt.execute("CREATE TABLE IF NOT EXISTS draws (id INTEGER PRIMARY KEY AUTOINCREMENT, date VARCHAR(20), numbers VARCHAR(5), winners INT, payout DOUBLE)");
            stmt.execute("CREATE TABLE IF NOT EXISTS winners (id INTEGER PRIMARY KEY AUTOINCREMENT, player VARCHAR(36), date VARCHAR(20), numbers VARCHAR(5), matches INT, payout DOUBLE)");
            stmt.execute("CREATE TABLE IF NOT EXISTS tickets (player VARCHAR(16), numbers VARCHAR(5), UNIQUE(player, numbers))");
            stmt.execute("CREATE TABLE IF NOT EXISTS jackpot (id INTEGER PRIMARY KEY, amount DOUBLE)");
            stmt.close();
        } catch (Exception e) {
            plugin.getLogger().severe("Could not setup database: " + e.getMessage());
        }
    }

    public void loadCurrentPot() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT amount FROM jackpot WHERE id = 1");
            if (rs.next()) {
                plugin.setCurrentPot(rs.getDouble("amount"));
            } else {
                PreparedStatement insertStmt = connection.prepareStatement("INSERT INTO jackpot (id, amount) VALUES (1, 0)");
                insertStmt.executeUpdate();
                insertStmt.close();
                plugin.setCurrentPot(0);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not load current pot: " + e.getMessage());
        }
    }

    public void saveCurrentPot() {
        try {
            PreparedStatement stmt = connection.prepareStatement("INSERT OR REPLACE INTO jackpot (id, amount) VALUES (1, ?)");
            stmt.setDouble(1, plugin.getCurrentPot());
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not save current pot: " + e.getMessage());
        }
    }

    public void closeConnection() {
        try {
            if (connection != null) {
                saveCurrentPot();
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not close database connection: " + e.getMessage());
        }
    }

    public void addTicket(String player, String numbers) {
        try {
            PreparedStatement checkStmt = connection.prepareStatement("SELECT 1 FROM tickets WHERE player = ? AND numbers = ?");
            checkStmt.setString(1, player);
            checkStmt.setString(2, numbers);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                rs.close();
                checkStmt.close();
                return;
            }
            rs.close();
            checkStmt.close();
            PreparedStatement stmt = connection.prepareStatement("INSERT INTO tickets (player, numbers) VALUES (?, ?)");
            stmt.setString(1, player);
            stmt.setString(2, numbers);
            stmt.executeUpdate();
            stmt.close();
            plugin.setCurrentPot(plugin.getCurrentPot() + plugin.getConfig().getDouble("ticket_price"));
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not add ticket: " + e.getMessage());
        }
    }

    public List<String> getPlayerTickets(String player) {
        List<String> tickets = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement("SELECT numbers FROM tickets WHERE player = ?");
            stmt.setString(1, player);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(rs.getString("numbers"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get player tickets: " + e.getMessage());
        }
        return tickets;
    }

    public String getLastWinNumbers() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT numbers FROM lastwin ORDER BY id DESC LIMIT 1");
            if (rs.next()) {
                String numbers = rs.getString("numbers");
                rs.close();
                stmt.close();
                return numbers;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get last win numbers: " + e.getMessage());
        }
        return null;
    }

    public void deleteWinNumbers() {
        try {
            Statement stmt = connection.createStatement();
            stmt.executeUpdate("DELETE FROM lastwin");
            stmt.executeUpdate("DELETE FROM draws");
            stmt.executeUpdate("DELETE FROM winners");
            stmt.close();
            Bukkit.broadcastMessage(plugin.getLanguageConfig().getString("message.win_numbers_deleted"));
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not delete win numbers: " + e.getMessage());
        }
    }

    public void performDraw(String winningNumbers) {
        if (getPlayerTicketsCount() == 0) {
            Bukkit.broadcastMessage(plugin.getLanguageConfig().getString("message.no_tickets"));
            return;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");
        java.util.Date dateUtil = new java.util.Date();
        String date = dateFormat.format(dateUtil);
        try {
            PreparedStatement stmt = connection.prepareStatement("INSERT INTO lastwin (numbers, date) VALUES (?, ?)");
            stmt.setString(1, winningNumbers);
            stmt.setString(2, date);
            stmt.executeUpdate();
            stmt.close();
            double payout = calculateWinnings(winningNumbers, date);
            PreparedStatement del = connection.prepareStatement("DELETE FROM tickets");
            del.executeUpdate();
            del.close();
            plugin.setCurrentPot(plugin.getCurrentPot() - payout);
            boolean rollbackEnabled = plugin.getConfig().getBoolean("rollback_enabled", true);
            double autofill = plugin.getConfig().getDouble("jackpot_autofill", 0);
            if (rollbackEnabled) {
                if (autofill > 0) {
                    plugin.setCurrentPot(plugin.getCurrentPot() + autofill);
                }
            } else {
                plugin.setCurrentPot(autofill);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not save winning numbers: " + e.getMessage());
        }
    }

    public void performTestDraw(String winningNumbers) {
        performDraw(winningNumbers);
    }

    public double getCurrentPot() {
        return plugin.getCurrentPot();
    }

    private double calculateWinnings(String winningNumbers, String date) {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT player, numbers FROM tickets");
            Map<String, String> playerTicketMap = new HashMap<>();
            Map<String, Integer> playerMatches = new HashMap<>();
            while (rs.next()) {
                String player = rs.getString("player");
                String numbers = rs.getString("numbers");
                int matches = countMatches(numbers, winningNumbers);
                if (matches >= 2) {
                    String ticketKey = player + "|" + numbers;
                    playerTicketMap.put(ticketKey, numbers);
                    playerMatches.put(ticketKey, matches);
                }
            }
            rs.close();
            stmt.close();
            if (playerMatches.isEmpty()) return 0;
            double pot = plugin.getCurrentPot();
            double totalPayout = 0;
            int totalWinners = 0;
            // Gewinnprozente aus der config.yml
            double twoCorrectPercent = plugin.getConfig().getDouble("payout.two_correct_percent", 0.01);
            double threeCorrectPercent = plugin.getConfig().getDouble("payout.three_correct_percent", 0.05);
            double fourCorrectPercent = plugin.getConfig().getDouble("payout.four_correct_percent", 0.15);
            double fiveCorrectPercent = plugin.getConfig().getDouble("payout.five_correct_percent", 0.80);
            // Zähle die Gewinner pro Klasse
            int twoCorrectWinners = 0;
            int threeCorrectWinners = 0;
            int fourCorrectWinners = 0;
            int fiveCorrectWinners = 0;
            for (int matches : playerMatches.values()) {
                switch (matches) {
                    case 2: twoCorrectWinners++; break;
                    case 3: threeCorrectWinners++; break;
                    case 4: fourCorrectWinners++; break;
                    case 5: fiveCorrectWinners++; break;
                }
            }
            // Verteile den Jackpot nach den Prozentsätzen
            for (Map.Entry<String, Integer> entry : playerMatches.entrySet()) {
                String ticketKey = entry.getKey();
                int matches = entry.getValue();
                String numbers = playerTicketMap.get(ticketKey);
                String[] parts = ticketKey.split("\\|");
                String playerName = parts[0];
                Player player = Bukkit.getPlayerExact(playerName);
                if (player == null) continue;
                double payout = 0;
                switch (matches) {
                    case 2:
                        if (twoCorrectWinners > 0) payout = (pot * twoCorrectPercent) / twoCorrectWinners;
                        break;
                    case 3:
                        if (threeCorrectWinners > 0) payout = (pot * threeCorrectPercent) / threeCorrectWinners;
                        break;
                    case 4:
                        if (fourCorrectWinners > 0) payout = (pot * fourCorrectPercent) / fourCorrectWinners;
                        break;
                    case 5:
                        if (fiveCorrectWinners > 0) payout = (pot * fiveCorrectPercent) / fiveCorrectWinners;
                        break;
                }
                if (payout > 0) {
                    plugin.getEconomyUtils().getEconomy().depositPlayer(player, payout);
                    player.sendMessage(plugin.getLanguageConfig().getString("message.win_notification")
                            .replace("{payout}", String.format("%.2f", payout))
                            .replace("{numbers}", numbers));
                    PreparedStatement winnerStmt = connection.prepareStatement(
                            "INSERT INTO winners (player, date, numbers, matches, payout) VALUES (?, ?, ?, ?, ?)");
                    winnerStmt.setString(1, player.getUniqueId().toString());
                    winnerStmt.setString(2, date);
                    winnerStmt.setString(3, winningNumbers);
                    winnerStmt.setInt(4, matches);
                    winnerStmt.setDouble(5, payout);
                    winnerStmt.executeUpdate();
                    winnerStmt.close();
                    totalPayout += payout;
                    totalWinners++;
                }
            }
            PreparedStatement drawStmt = connection.prepareStatement(
                    "INSERT INTO draws (date, numbers, winners, payout) VALUES (?, ?, ?, ?)");
            drawStmt.setString(1, date);
            drawStmt.setString(2, winningNumbers);
            drawStmt.setInt(3, totalWinners);
            drawStmt.setDouble(4, totalPayout);
            drawStmt.executeUpdate();
            drawStmt.close();
            return totalPayout;
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not calculate winnings: " + e.getMessage());
        }
        return 0;
    }

    private int countMatches(String ticketNumbers, String winningNumbers) {
        int matches = 0;
        for (int i = 0; i < 5; i++) {
            if (ticketNumbers.charAt(i) == winningNumbers.charAt(i)) {
                matches++;
            }
        }
        return matches;
    }

    public List<String> getDrawHistory() {
        List<String> history = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM draws ORDER BY id DESC");
            while (rs.next()) {
                history.add(rs.getString("date") + "|" + rs.getString("numbers") + "|" + rs.getInt("winners") + "|" + rs.getDouble("payout"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get draw history: " + e.getMessage());
        }
        return history;
    }

    public List<String> getWinners() {
        List<String> winners = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM winners ORDER BY id DESC");
            while (rs.next()) {
                winners.add(
                    rs.getString("player") + "|" +
                    rs.getString("date") + "|" +
                    rs.getString("numbers") + "|" +
                    rs.getInt("matches") + "|" +
                    rs.getDouble("payout")
                );
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get winners: " + e.getMessage());
        }
        return winners;
    }

    public List<String> getPlayersWithTickets() {
        List<String> players = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DISTINCT player FROM tickets");
            while (rs.next()) {
                players.add(rs.getString("player"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get players with tickets: " + e.getMessage());
        }
        return players;
    }

    public int getPlayerTicketsCount() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM tickets");
            int count = rs.getInt(1);
            rs.close();
            stmt.close();
            return count;
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get player tickets count: " + e.getMessage());
        }
        return 0;
    }

    public int getPlayerTicketCount(String player) {
        try {
            PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM tickets WHERE player = ?");
            stmt.setString(1, player);
            ResultSet rs = stmt.executeQuery();
            int count = rs.getInt(1);
            rs.close();
            stmt.close();
            return count;
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not get player ticket count: " + e.getMessage());
        }
        return 0;
    }

    public void deleteAllTickets() {
        try {
            PreparedStatement stmt = connection.prepareStatement("DELETE FROM tickets");
            stmt.executeUpdate();
            stmt.close();
            plugin.setCurrentPot(0);
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not delete all tickets: " + e.getMessage());
        }
    }

    public void deleteWinners() {
        try {
            PreparedStatement stmt = connection.prepareStatement("DELETE FROM winners");
            stmt.executeUpdate();
            stmt.close();
            Bukkit.broadcastMessage(plugin.getLanguageConfig().getString("message.winners_deleted"));
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not delete winners: " + e.getMessage());
        }
    }

    public void deleteTicket(String player, String numbers) {
        try {
            PreparedStatement stmt = connection.prepareStatement("DELETE FROM tickets WHERE player = ? AND numbers = ?");
            stmt.setString(1, player);
            stmt.setString(2, numbers);
            stmt.executeUpdate();
            stmt.close();
            plugin.setCurrentPot(plugin.getCurrentPot() - plugin.getConfig().getDouble("ticket_price"));
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not delete ticket: " + e.getMessage());
        }
    }
}
