package org.leralix.tan.data.upgrade.rewards.bool;

import org.leralix.tan.data.upgrade.rewards.AggregatableStat;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;

import java.util.List;

public class EnableWarDeclaration extends BooleanStat implements AggregatableStat<EnableWarDeclaration> {

    public EnableWarDeclaration(){
        super(false);
    }

    public EnableWarDeclaration(boolean state) {
        super(state);
    }

    @Override
    public EnableWarDeclaration aggregate(List<EnableWarDeclaration> stats) {
        for (EnableWarDeclaration stat : stats) {
            if (stat.state) {
                return new EnableWarDeclaration(true);
            }
        }
        return new EnableWarDeclaration(false);
    }

    @Override
    public EnableWarDeclaration scale(int factor) {
        // Upgrade is not bought
        if(factor == 0){
            return new EnableWarDeclaration(false);
        }
        return this;
    }

    @Override
    public FilledLang getStatReward(LangType langType, int level, int maxLevel) {
        return getStatReward(langType, level);
    }

    @Override
    public Lang getStatName() {
        return Lang.UNLOCK_WAR_DECLARATION;
    }
}
