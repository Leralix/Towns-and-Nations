package org.leralix.tan.utils.graphic;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;
import org.bukkit.plugin.Plugin;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.relation.TownRelation;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.constants.Constants;

/**
 * Handles teams for scoreboard color coding
 */
public class TeamUtils {

    private final Plugin plugin;
    private final PlayerDataStorage playerDataStorage;

    public TeamUtils(Plugin plugin, PlayerDataStorage playerDataStorage) {
        this.plugin = plugin;
        this.playerDataStorage = playerDataStorage;
    }

    /**
     * Update the color of all the scoreboards
     */
    public void updateAllScoreboardColor(){
        if(Constants.enableColorUsernames()){
            for(Player player : Bukkit.getOnlinePlayers())
                setIndividualScoreBoard(player);
        }
    }

    /**
     * Set the color of the scoreboard of a player
     * @param player    The player to set the scoreboard color of
     */

    public void setIndividualScoreBoard(Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> setIndividualScoreBoardSync(player));
    }

    private void setIndividualScoreBoardSync(Player player) {
        if(!Constants.enableColorUsernames())
            return;

        ScoreboardManager scoreboardManager = Bukkit.getScoreboardManager();

        Scoreboard board = scoreboardManager.getNewScoreboard();

        for (TownRelation relation : TownRelation.values()) {
            Team team = board.getTeam(relation.toString());

            if (team == null) {
                team = board.registerNewTeam(relation.toString());
            }

            team.setColor(relation.getColor());
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
        }
        player.setScoreboard(board);

        for (Player otherPlayer : Bukkit.getOnlinePlayers()) {

            if(playerDataStorage.get(otherPlayer).hasTown()){
                addPlayerToCorrectTeam(otherPlayer, player);
                if(!otherPlayer.getUniqueId().equals(player.getUniqueId())) //If player is not himself, no need to do it twice
                    addPlayerToCorrectTeam(player, otherPlayer);
            }
        }
    }

    /**
     * Add a player to the correct team
     * @param player        The player's scoreboard
     * @param playerToAdd         The player to add to the team scoreboard
     */
    public void addPlayerToCorrectTeam(Player player, Player playerToAdd) {

        ITanPlayer tanPlayer = playerDataStorage.get(player);
        ITanPlayer tanPlayerToAdd = playerDataStorage.get(playerToAdd);

        if(!tanPlayerToAdd.hasTown() || !tanPlayer.hasTown())
            return;

        TownRelation relation = tanPlayer.getRelationWithPlayer(tanPlayerToAdd);
        if(relation == null)
            return;

        Scoreboard scoreboard = player.getScoreboard();
        Team playerTeam = scoreboard.getTeam(relation.toString());
        if(playerTeam == null){ //Player did not have a town when he logged in. No team was created for him.
            setIndividualScoreBoard(player);
            playerTeam = scoreboard.getTeam(relation.toString());
        }
        if(playerTeam == null)
            return;
        playerTeam.addEntry(playerToAdd.getName());

    }

}
