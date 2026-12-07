package org.leralix.tan.data.territory.economy;

import org.leralix.tan.gui.cosmetic.IconManager;
import dev.triumphteam.gui.guis.Gui;
import org.bukkit.entity.Player;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.TerritoryData;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.text.StringUtil;

import java.util.Collections;
import java.util.List;

public class OverlordTaxLine extends ProfitLine {

    double tax;

    public OverlordTaxLine(TerritoryData territoryData, Territory overlord) {
        super(territoryData);
        tax = -overlord.getTax();
    }

    @Override
    protected double getMoney() {
        return tax;
    }

    public List<FilledLang> getLine() {
        return Collections.singletonList(Lang.OVERLORD_TAX_LINE.get(StringUtil.getColoredMoney(getMoney())));
    }

    @Override
    public void addItems(IconManager iconManager, Gui gui, Player player, ITanPlayer playerData, LangType langType) {
        // Overlord tax cannot be edited.
    }

    @Override
    public boolean isRecurrent() {
        return true;
    }


}
