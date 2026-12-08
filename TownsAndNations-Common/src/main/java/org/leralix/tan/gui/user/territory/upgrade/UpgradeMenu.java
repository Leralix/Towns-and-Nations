package org.leralix.tan.gui.user.territory.upgrade;

import org.leralix.tan.storage.database.transactions.TransactionType;
import dev.triumphteam.gui.components.util.GuiFiller;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.upgrade.TerritoryStats;
import org.leralix.tan.data.upgrade.Upgrade;
import org.leralix.tan.data.upgrade.rewards.IndividualStat;
import org.leralix.tan.gui.BasicGui;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.api.internal.managers.RequirementManager;
import org.leralix.tan.gui.service.requirements.IndividualRequirement;
import org.leralix.tan.gui.service.requirements.MoneyRequirement;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class  UpgradeMenu extends BasicGui {

    protected final Territory territoryData;
    private int scrollIndex;
    private final int maxLevel;

    public UpgradeMenu(Player player, Territory territoryData, BasicGui returnGui){
        super(player, Lang.HEADER_TERRITORY_UPGRADE, 6);
        this.territoryData = territoryData;
        this.scrollIndex = 0;
        this.maxLevel = Constants.getTerritoryMaxLevel(territoryData);
        open();
    }


    @Override
    public void open() {
        generateMenuPart();
        generateUpgrades();

        gui.open(player);
    }

    private void generateUpgrades() {

        gui.setItem(1, 1, getTerritoryStats(territoryData));


        TerritoryStats territoryStats = territoryData.getNewLevel();
        int townLevel = territoryStats.getMainLevel();
        //Fill the 5 rows of colored due to town level.

        var unlockedFiller = getUnnamedItem(Material.LIME_STAINED_GLASS_PANE);
        var unlockedLevels = iconManager.get(Material.GREEN_STAINED_GLASS_PANE);
        var lockedFiller = iconManager.get(Material.IRON_BARS)
                .setName(Lang.LEVEL_LOCKED.translate(langType))
                .asGuiItem(player, langType);
        var lockedLevels = iconManager.get(Material.RED_STAINED_GLASS_PANE);
        var aboveMaxLevel = iconManager.get(Material.BLACK_STAINED_GLASS_PANE);

        for(int i = 2; i < 10; i++){
            int adaptedCursor = i - 2 + scrollIndex;

            if(adaptedCursor >= maxLevel){
                gui.getFiller().fillBetweenPoints(1, i, 4, i, lockedFiller);
                gui.setItem(5, i, aboveMaxLevel.setName(Lang.MAX_LEVEL_REACHED.get( Integer.toString(adaptedCursor + 1)).translate(tanPlayer)).asGuiItem(player, langType));
            }
            else if(adaptedCursor > townLevel){
                gui.getFiller().fillBetweenPoints(1, i, 4, i, lockedFiller);
                gui.setItem(5, i, lockedLevels.setName(Lang.LEVEL_LOCKED_WITH_LEVEL.get(Integer.toString(adaptedCursor + 1)).translate(tanPlayer)).asGuiItem(player, langType));
            }
            else if(adaptedCursor == townLevel){
                gui.getFiller().fillBetweenPoints(1, i, 4, i, lockedFiller);
                gui.setItem(5, i, getUpgradeTownButton());
            }
            else {
                gui.getFiller().fillBetweenPoints(1, i, 4, i, unlockedFiller);
                gui.setItem(5, i, unlockedLevels.setName(Lang.LEVEL_UNLOCKED_WITH_LEVEL.get(Integer.toString(adaptedCursor + 1)).translate(tanPlayer)).asGuiItem(player, langType));
            }
        }


        for(Upgrade upgrade : Constants.getUpgradeStorage().getUpgrades(territoryData)){

            int row =  upgrade.getRow() + 1;
            int column = upgrade.getColumn() + 2 - scrollIndex;

            if(column > 9 || column < 2 || row > 4 || row < 1){
                continue;
            }
            int levelOfUpgrade = territoryStats.getLevel(upgrade) ;
            int maxLevelOfUpgrade = upgrade.getMaxLevel();

            gui.setItem(row, column, getUpgradeItem(upgrade, levelOfUpgrade, maxLevelOfUpgrade));
        }
    }

    protected @NotNull GuiItem getUpgradeItem(Upgrade upgrade, int levelOfUpgrade, int maxLevelOfUpgrade) {
        List<FilledLang> desc = buildUpgradeDescription(upgrade, levelOfUpgrade, maxLevelOfUpgrade);

        return iconManager.get(upgrade.getIconMaterial())
                .setName(upgrade.getName().translate(langType))
                .setDescription(desc)
                .setRequirements(upgrade.getRequirements(territoryData, player))
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_UPGRADE)
                .setAction(action -> {
                    if(action.isLeftClick()){
                        TanChatUtils.message(player, Lang.BASIC_LEVEL_UP.translate(langType), SoundEnum.LEVEL_UP);
                        territoryData.getNewLevel().levelUp(upgrade);
                        open();
                    }
                })
                .asGuiItem(player, langType);
    }

    protected List<FilledLang> buildUpgradeDescription(Upgrade upgrade, int levelOfUpgrade, int maxLevelOfUpgrade) {
        List<FilledLang> upgradeDescription = upgrade.getDescription(langType);

        List<FilledLang> desc = new ArrayList<>();
        if(!upgradeDescription.isEmpty()){
            desc.addAll(upgradeDescription);
            desc.add(Lang.EMPTY.get());
        }
        desc.add(Lang.UPGRADE_CURRENT_LEVEL.get(Integer.toString(levelOfUpgrade), Integer.toString(maxLevelOfUpgrade)));
        desc.add(Lang.EMPTY.get());
        desc.add(Lang.GUI_TOWN_LEVEL_UP_UNI_DESC4.get());
        for(IndividualStat individualStat : upgrade.getRewards()){
            desc.add(individualStat.getStatReward(langType, levelOfUpgrade, maxLevelOfUpgrade));
        }
        return desc;
    }

    protected @NotNull GuiItem getTerritoryStats(Territory territoryData) {

        List<FilledLang> desc = new ArrayList<>();
        desc.add(Lang.EMPTY.get());

        for(IndividualStat stat : territoryData.getNewLevel().getAllStats()){
            desc.add(stat.getStatReward(langType));
        }

        return iconManager.get(territoryData.getIcon())
                .setName(territoryData.getName())
                .setDescription(desc)
                .asGuiItem(player, langType);

    }

    private void generateMenuPart() {
        gui.getFiller().fillBottom(getUnnamedItem(Material.GRAY_STAINED_GLASS_PANE));
        gui.getFiller().fillSide(GuiFiller.Side.LEFT, Collections.singletonList(getUnnamedItem(Material.GRAY_STAINED_GLASS_PANE)));

        gui.setItem(6, 8, getRightButton());
        gui.setItem(6, 7, getLeftButton());

        gui.setItem(6, 1, createBackArrow(player, player1 -> territoryData.openMainMenu(player1, tanPlayer), langType));
    }

    protected @NotNull GuiItem getUpgradeTownButton() {

        TerritoryStats level = territoryData.getNewLevel();
        int currentLevel = level.getMainLevel();
        int nextLevelPrice = level.getMoneyRequiredForLevelUp();

        return iconManager.get(IconKey.LEVEL_UP_ICON)
                .setName(Lang.GUI_TERRITORY_LEVEL_UP.translate(langType))
                .setDescription(
                        Lang.GUI_TOWN_LEVEL_UP_DESC1.get(Integer.toString(currentLevel)),
                        Lang.GUI_TOWN_LEVEL_UP_DESC2.get(Integer.toString(currentLevel + 1), Integer.toString(nextLevelPrice))
                )
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_PROCEED)
                .setRequirements(getLevelUpRequirements(currentLevel, nextLevelPrice))
                .setAction( action -> {
                    if(action.isLeftClick()){
                        territoryData.getNewLevel().levelUpMain();
                        TanChatUtils.message(player, Lang.BASIC_LEVEL_UP.translate(langType), SoundEnum.LEVEL_UP);
                        open();
                    }
                })
                .asGuiItem(player, langType);
    }

    private List<IndividualRequirement> getLevelUpRequirements(int currentLevel, int nextLevelPrice) {
        List<IndividualRequirement> requirements = new ArrayList<>();
        requirements.add(new MoneyRequirement(territoryData, nextLevelPrice, TransactionType.TERRITORY_LEVEL_UP));
        requirements.addAll(RequirementManager.getInstance().getLevelUpRequirements(territoryData, currentLevel, player));
        return requirements;
    }

    private @NotNull GuiItem getRightButton() {

        int maxScroll = maxLevel - 8;
        int minScroll = 0;

        return iconManager.get(IconKey.RIGHT_ARROW)
                .setName(Lang.GUI_GENERIC_UP.translate(langType))
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_PROCEED)
                .setAction( action -> {
                    if(maxScroll < minScroll){
                        action.setCancelled(true);
                    }
                    else {
                        scrollIndex = Math.min(scrollIndex + 1, maxScroll);
                        generateUpgrades();
                        gui.open(player);
                    }
                })
                .asGuiItem(player, langType);
    }

    private @NotNull GuiItem getLeftButton() {
        return iconManager.get(IconKey.LEFT_ARROW)
                .setName(Lang.GUI_GENERIC_DOWN.translate(langType))
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_PROCEED)
                .setAction( action -> {
                    scrollIndex = Math.max(0, scrollIndex - 1);
                    generateUpgrades();
                    gui.open(player);
                })
                .asGuiItem(player, langType);
    }
}
