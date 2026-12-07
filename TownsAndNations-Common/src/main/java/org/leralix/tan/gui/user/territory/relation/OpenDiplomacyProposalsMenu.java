package org.leralix.tan.gui.user.territory.relation;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.relation.DiplomacyProposal;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;

import java.util.ArrayList;
import java.util.List;

public class OpenDiplomacyProposalsMenu extends IteratorGUI {

    private final Territory territoryData;

    public OpenDiplomacyProposalsMenu(Player player, Territory territoryData) {
        super(player, Lang.HEADER_RELATIONS.get(territoryData.getName()), 6);
        this.territoryData = territoryData;
        open();
    }


    @Override
    public void open() {
        iterator(getDiplomacyProposals(langType), p -> new OpenDiplomacyMenu(player, territoryData));
        gui.open(player);
    }

    private List<GuiItem> getDiplomacyProposals(LangType langType) {
        ArrayList<GuiItem> guiItems = new ArrayList<>();

        for (DiplomacyProposal diplomacyProposal : territoryData.getAllDiplomacyProposal()) {
            guiItems.add(diplomacyProposal.createGuiItem(iconManager, this, langType).asGuiItem(player, langType));
        }
        return guiItems;
    }
}
