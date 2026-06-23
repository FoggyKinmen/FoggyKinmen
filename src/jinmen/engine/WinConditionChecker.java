package jinmen.engine;

import jinmen.model.ResourcePool;
import jinmen.model.WinResult;

/**
 * win/lose logic
 *
 * jinmen win (滿足任一)
 *   1. clean all CCPs
 *   2. round 6 ends
 *      CCPs still alive,
 *      but 三項資源皆>0 && sum>=11
 *
 * ccp win (滿足任一)jinmen win (滿足任一)
 *   1. 任一資源降至0
 *   2. round 6 ends
 *   CCPs still alive
 *   && 三項資源sum<=10
 *
 * 兩方同時滿足時 => 先達成者優先
 */

public class WinConditionChecker {

    public static final int MAX_ROUNDS   = 6;
    public static final int ROC_WIN_SUM  = 11;
    public static final int CCP_WIN_SUM  = 10;

    public WinResult checkImmediate(ResourcePool res, boolean allCcpDead) {
        if (allCcpDead) {
            return WinResult.rocWin("所有共匪角色已清除, 金門守住了!");
        }
        if (res.anyDepleted()) {
            var dep = res.getFirstDepleted();
            assert dep != null;
            return WinResult.ccpWin(dep.getDisplayName() + "歸零：" + dep.getDepletionMessage());
        }
        return WinResult.ongoing();
    }

    public WinResult checkEndOfGame(ResourcePool res) {
        if (!res.allAboveZero()) {
            var dep = res.getFirstDepleted();
            assert dep != null;
            return WinResult.ccpWin(dep.getDisplayName() + "歸零：" + dep.getDepletionMessage());
        }
        int total = res.total();
        if (total >= ROC_WIN_SUM) {
            return WinResult.rocWin(
                    String.format("第%d回合結束, 三項資源皆>0 且總和 %d ≥ %d, 守住金門!",
                            MAX_ROUNDS, total, ROC_WIN_SUM));
        } else {
            return WinResult.ccpWin(
                    String.format("第%d回合結束, 共匪存活且資源總和 %d ≤ %d, 共匪達成目標!",
                            MAX_ROUNDS, total, CCP_WIN_SUM));
        }
    }
}
