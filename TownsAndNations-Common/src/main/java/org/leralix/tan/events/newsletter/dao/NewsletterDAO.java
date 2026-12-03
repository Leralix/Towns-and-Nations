package org.leralix.tan.events.newsletter.dao;

import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.timezone.TimeZoneManager;
import org.leralix.tan.events.newsletter.NewsletterType;
import org.leralix.tan.events.newsletter.news.Newsletter;

import javax.sql.DataSource;
import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

public class NewsletterDAO {
    private final Map<NewsletterType, NewsletterSubDAO<?>> subDaos = new EnumMap<>(NewsletterType.class);
    private final DataSource dataSource;
    private final TimeZoneManager timeZoneManager;

    public NewsletterDAO(DataSource dataSource, TimeZoneManager timeZoneManager) {
        this.dataSource = dataSource;
        this.timeZoneManager = timeZoneManager;
        createTableIfNotExists();

        // Initialiser les sous-DAO
        subDaos.put(NewsletterType.TOWN_CREATED, new PlayerCreateTownDAO(dataSource));
        subDaos.put(NewsletterType.TOWN_DELETED, new PlayerDeleteTownDAO(dataSource));
        subDaos.put(NewsletterType.PLAYER_APPLICATION, new PlayerApplicationDAO(dataSource));
        subDaos.put(NewsletterType.PLAYER_JOIN_TOWN, new PlayerJoinTownDAO(dataSource));
        subDaos.put(NewsletterType.REGION_CREATED, new PlayerCreateRegionDAO(dataSource));
        subDaos.put(NewsletterType.REGION_DELETED, new PlayerDeleteRegionDAO(dataSource));
        subDaos.put(NewsletterType.NATION_CREATED, new PlayerCreateNationDAO(dataSource));
        subDaos.put(NewsletterType.NATION_DELETED, new PlayerDeleteNationDAO(dataSource));
        subDaos.put(NewsletterType.TERRITORY_VASSAL_PROPOSAL, new TerritoryVassalProposalDAO(dataSource));
        subDaos.put(NewsletterType.TERRITORY_VASSAL_ACCEPTED, new TerritoryVassalAcceptedDAO(dataSource));
        subDaos.put(NewsletterType.TERRITORY_VASSAL_FORCED, new TerritoryVassalForcedDAO(dataSource));
        subDaos.put(NewsletterType.TERRITORY_VASSAL_INDEPENDENT, new TerritoryVassalIndependentDAO(dataSource));
        subDaos.put(NewsletterType.DIPLOMACY_ACCEPTED, new DiplomacyAcceptedDAO(dataSource));
        subDaos.put(NewsletterType.DIPLOMACY_PROPOSAL, new DiplomacyProposalDAO(dataSource));
        subDaos.put(NewsletterType.LANDMARK_CLAIMED, new LandmarkClaimedDAO(dataSource));
        subDaos.put(NewsletterType.LANDMARK_UNCLAIMED, new LandmarkUnclaimedDAO(dataSource));
        subDaos.put(NewsletterType.WAR_DECLARED, new WarDeclaredDAO(dataSource));
        subDaos.put(NewsletterType.ATTACK_DECLARED, new AttackDeclaredDAO(dataSource));
        subDaos.put(NewsletterType.ATTACK_CANCELLED, new AttackCancelledDAO(dataSource));
        subDaos.put(NewsletterType.ATTACK_ENDED, new AttackEndedDAO(dataSource));
        subDaos.put(NewsletterType.WAR_ENDED, new WarEndedDAO(dataSource));
    }

    private void createTableIfNotExists() {
        String sql1 = "CREATE TABLE IF NOT EXISTS newsletter (" +
                "id VARCHAR(36) PRIMARY KEY, " +
                "type VARCHAR(255) NOT NULL, " +
                "date_created TIMESTAMP NOT NULL)";
        String sql2 = "CREATE TABLE IF NOT EXISTS newsletter_read (" +
                "newsletter_id VARCHAR(36) NOT NULL, " +
                "player_id VARCHAR(36) NOT NULL, " +
                "PRIMARY KEY (newsletter_id, player_id))";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql1);
            stmt.executeUpdate(sql2);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create newsletter tables", e);
        }
    }

    public void save(Newsletter newsletter) throws SQLException {
        String sql = "INSERT INTO newsletter (id, type, date_created) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setObject(1, newsletter.getId());
                ps.setString(2, newsletter.getType().name());
                ps.setTimestamp(3, Timestamp.from(Instant.ofEpochMilli(newsletter.getDate())));
                ps.executeUpdate();
            }

            NewsletterSubDAO subDAO = subDaos.get(newsletter.getType());
            if (subDAO == null) {
                throw new IllegalStateException("No DAO for type " + newsletter.getType());
            }

            subDAO.save(newsletter, conn);

            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save newsletter", e);
        }
    }

    public void markAsRead(UUID newsletterId, UUID playerId) {
        String sql = "INSERT INTO newsletter_read (newsletter_id, player_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, newsletterId);
            ps.setObject(2, playerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add entry in newsletter_read table", e);
        }
    }

    public boolean hasRead(UUID newsletterId, UUID playerId) {
        String sql = "SELECT 1 FROM newsletter_read WHERE newsletter_id = ? AND player_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, newsletterId);
            ps.setObject(2, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check if newsletter has been read", e);
        }
    }

    public List<Newsletter> getNewsletters() {
        String sql = "SELECT * FROM newsletter WHERE date_created <= ? ORDER BY date_created DESC";
        List<Newsletter> newsletters = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.from(Instant.now()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UUID id = UUID.fromString(rs.getString("id"));
                    Timestamp timestamp = rs.getTimestamp("date_created");
                    if (timestamp == null) {
                        TownsAndNations.getPlugin().getLogger().warning("Newsletter " + id + " has null date_created, skipping.");
                        continue;
                    }

                    LocalDateTime createdAt = timestamp.toLocalDateTime();
                    String typeName = rs.getString("type");

                    if (!NewsletterType.isValidEnumValue(typeName)) {
                        TownsAndNations.getPlugin().getLogger().severe("Invalid newsletter type: " + typeName);
                        removeNewsletter(id);
                        continue;
                    }

                    NewsletterType type = NewsletterType.valueOf(typeName);
                    NewsletterSubDAO<?> subDAO = subDaos.get(type);
                    if (subDAO == null) {
                        TownsAndNations.getPlugin().getLogger().severe("No DAO for newsletter type " + type + ", id: " + id);
                        continue;
                    }

                    ZoneOffset zoneOffset = timeZoneManager.getTimezoneEnum().toZoneOffset();
                    long createdAtMillis = createdAt.toInstant(zoneOffset).toEpochMilli();
                    Newsletter newsletter = subDAO.load(id, createdAtMillis, conn);
                    if (newsletter != null) {
                        newsletters.add(newsletter);
                    }
                }
            }
        } catch (SQLException e) {
            TownsAndNations.getPlugin().getLogger().severe("Failed to retrieve newsletters: " + e.getMessage());
            return Collections.emptyList();
        }

        return newsletters;
    }

    private void removeNewsletter(UUID id) {
        String sql = "DELETE FROM newsletter WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove newsletter", e);
        }
    }

    public void deleteOldNewsletters(int nbDays) {
        Duration duration = Duration.ofDays(nbDays);
        LocalDateTime cutoff = LocalDateTime.now().minus(duration);

        String selectSql = "SELECT id, type FROM newsletter WHERE date_created < ?";
        List<UUID> idsToDelete = new ArrayList<>();
        List<NewsletterType> typesToDelete = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setTimestamp(1, Timestamp.valueOf(cutoff));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String idStr = rs.getString("id");
                    String typeStr = rs.getString("type");

                    if (!NewsletterType.isValidEnumValue(typeStr)) {
                        continue;
                    }

                    idsToDelete.add(UUID.fromString(idStr));
                    typesToDelete.add(NewsletterType.valueOf(typeStr));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to select old newsletters", e);
        }

        for (int i = 0; i < idsToDelete.size(); i++) {
            UUID id = idsToDelete.get(i);
            NewsletterType type = typesToDelete.get(i);

            NewsletterSubDAO<?> subDAO = subDaos.get(type);
            if (subDAO != null) {
                subDAO.delete(id);
            }

            removeNewsletter(id);
        }
    }

    public void markAllAsRead(Player player) {

        String playerId = player.getUniqueId().toString();

        List<Newsletter> newsletters = getNewsletters();
        if (newsletters.isEmpty()) return;
        List<UUID> ids = newsletters.stream()
                .map(Newsletter::getId)
                .toList();

        if (ids.isEmpty()) return;

        String checkSql = "SELECT newsletter_id FROM newsletter_read WHERE player_id = ?";
        Set<String> alreadyRead = new HashSet<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, playerId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                while (rs.next()) {
                    alreadyRead.add(rs.getString("newsletter_id"));
                }
            }

            String insertSql = "INSERT INTO newsletter_read (newsletter_id, player_id) VALUES (?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                conn.setAutoCommit(false);
                insertStmt.setString(2, playerId);
                for (UUID nid : ids) {
                    if (alreadyRead.contains(nid.toString())) continue;
                    insertStmt.setString(1, nid.toString());
                    insertStmt.addBatch();
                }
                insertStmt.executeBatch();
                conn.commit();
            }
        }
        catch (SQLException e) {
            throw new RuntimeException("Failed to mark newsletters as read in batch : " + e.getMessage(), e);
        }
    }
}
