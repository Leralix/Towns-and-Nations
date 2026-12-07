package org.leralix.tan.data.territory.economy;

import org.leralix.tan.gui.cosmetic.IconManager;
import dev.triumphteam.gui.guis.Gui;
import org.bukkit.entity.Player;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.text.StringUtil;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class Budget {


    private final List<ProfitLine> profitList;

    public Budget() {
        profitList = new LinkedList<>();
    }

    public void addProfitLine(ProfitLine profitLine) {
        profitList.add(profitLine);
    }


    public List<FilledLang> createLore() {
        double total = 0;
        LinkedList<FilledLang> lore = new LinkedList<>();

        Collections.sort(profitList);
        for (ProfitLine profitLine : profitList) {
            if (profitLine.isRecurrent()) {
                lore.addAll(profitLine.getLine());
                total += profitLine.getMoney();
            }
        }
        lore.addFirst(Lang.TOTAL_ESTIMATED_EVOLUTION.get(StringUtil.getColoredMoney(total)));
        return lore;
    }

    public void createGui(IconManager iconManager, Gui gui, Player player, ITanPlayer tanPlayer, LangType langType) {
        for (ProfitLine profitLine : profitList) {
            profitLine.addItems(iconManager, gui, player, tanPlayer, langType);
        }
    }
}
