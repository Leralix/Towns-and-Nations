package org.leralix.tan.data.territory.economy;

import org.leralix.tan.gui.cosmetic.IconManager;
import dev.triumphteam.gui.guis.Gui;
import org.bukkit.entity.Player;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.TerritoryData;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.text.StringUtil;

import java.util.Collections;
import java.util.List;

public abstract class TaxProfitLine extends ProfitLine {

    protected double actualTaxes = 0;
    protected double missingTaxes = 0;

    protected TaxProfitLine(TerritoryData territoryData) {
        super(territoryData);
    }

    @Override
    protected double getMoney() {
        return actualTaxes;
    }

    @Override
    public List<FilledLang> getLine() {
        if (missingTaxes > 0)
            return Collections.singletonList(Lang.PLAYER_TAX_MISSING_LINE.get(StringUtil.getColoredMoney(getMoney()), Double.toString(missingTaxes)));
        else
            return Collections.singletonList(Lang.PLAYER_TAX_LINE.get(StringUtil.getColoredMoney(getMoney())));
    }

    @Override
    public final void addItems(IconManager iconManager, Gui gui, Player player, ITanPlayer playerData, LangType lang) {
        double taxRate = territoryData.getTax();
        addDecreaseItem(iconManager, gui, player, playerData, lang, taxRate);
        addInfoItem(iconManager, gui, player, lang, playerData, taxRate);
        addIncreaseItem(iconManager, gui, player, playerData, lang);
    }

    @Override
    public boolean isRecurrent() {
        return true;
    }
}
