package org.leralix.tan.gui.user.territory;

import org.leralix.tan.storage.database.transactions.TransactionType;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.lib.utils.SoundUtil;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.relation.TownRelation;
import org.leralix.tan.gui.BasicGui;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.gui.common.ConfirmMenu;
import org.leralix.tan.gui.service.requirements.IndividualRequirement;
import org.leralix.tan.gui.service.requirements.MoneyRequirement;
import org.leralix.tan.gui.user.war.WarMenuDispatch;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.stored.TributeStorage;
import org.leralix.tan.storage.stored.WarStorage;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.text.TanChatUtils;
import org.leralix.tan.war.War;

import java.util.ArrayList;
import java.util.List;

public class DeclareWarMenu extends IteratorGUI {

    private final BasicGui returnMenu;

    private final Territory territoryData;

    public DeclareWarMenu(Player player, Territory territoryData, BasicGui returnMenu) {
        super(player, Lang.HEADER_DECLARE_WAR, 3);
        this.territoryData = territoryData;
        this.returnMenu = returnMenu;
        open();
    }

    @Override
    public void open() {
        iterator(getTerritoryToDeclareOn(), p -> returnMenu.open());
        gui.open(player);
    }

    private List<GuiItem> getTerritoryToDeclareOn() {
        List<GuiItem> res = new ArrayList<>();

        for (Territory iterateTerritory : territoryData.getRelations().getTerritoriesWithRelation(TownRelation.WAR)) {
            res.add(getDeclareWarButton(iterateTerritory));
        }
        return res;
    }

    private GuiItem getDeclareWarButton(Territory iterateTerritory) {
        WarStorage warStorage = TownsAndNations.getPlugin().getWarStorage();

        return iterateTerritory.getIconWithInformationAndRelation(iconManager, territoryData, langType)
                .setClickToAcceptMessage(Lang.GUI_TOWN_ATTACK_TOWN_DESC1)
                .setAction(action -> {
                    if (warStorage.isTerritoryAtWarWith(territoryData, iterateTerritory)) {
                        TanChatUtils.message(player, Lang.GUI_TOWN_ATTACK_ALREADY_ATTACKING.translate(tanPlayer));
                        SoundUtil.playSound(player, SoundEnum.NOT_ALLOWED);
                        return;
                    }

                    if (Constants.isWarRequiringUpgrade()
                            && territoryData instanceof org.leralix.tan.data.territory.Town
                            && !territoryData.getNewLevel().getStat(org.leralix.tan.data.upgrade.rewards.bool.EnableWarDeclaration.class).isEnabled()) {
                        TanChatUtils.message(tanPlayer, Lang.TERRITORY_NOT_ENOUGH_LEVEL.get(Lang.UNLOCK_WAR_DECLARATION), SoundEnum.NOT_ALLOWED);
                        return;
                    }

                    int nbAllies = iterateTerritory.getRelations().getTerritoriesIDWithRelation(TownRelation.ALLIANCE).size();

                    List<FilledLang> confirmDescription = new ArrayList<>();

                    confirmDescription.add(
                            Lang.DECLARE_WAR_CONFIRM_MESSAGE.get(
                                    territoryData.getColoredName(),
                                    iterateTerritory.getColoredName()
                            )
                    );
                    confirmDescription.add(
                            Lang.DECLARE_WAR_NUMBER_OF_ALLIES.get(
                                    iterateTerritory.getColoredName(),
                                    Integer.toString(nbAllies)
                            )
                    );

                    List< IndividualRequirement> requirements = new ArrayList<>();
                    if(Constants.getWarDeclareCost() > 0){
                        requirements.add(new MoneyRequirement(territoryData, Constants.getWarDeclareCost(), TransactionType.WAR_DECLARATION));
                    }

                    new ConfirmMenu(
                            player,
                            confirmDescription,
                            requirements,
                            () -> {
                                SoundUtil.playSound(player, SoundEnum.WAR);
                                War newWar = warStorage.newWar(territoryData, iterateTerritory);
                                TributeStorage tributeStorage = TownsAndNations.getPlugin().getTributeStorage();
                                tributeStorage.getTribute(territoryData, iterateTerritory).ifPresent(tributeStorage::deleteTribute);
                                WarMenuDispatch.openMenu(player, newWar, territoryData);
                            },
                            this::open
                    );
                })
                .asGuiItem(player, langType);
    }
}
