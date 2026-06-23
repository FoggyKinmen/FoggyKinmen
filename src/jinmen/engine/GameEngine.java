package jinmen.engine;

import jinmen.event.GameEvent;
import jinmen.event.GameEvent.Type;
import jinmen.model.DayAction;
import jinmen.model.NightPhase;
import jinmen.model.ResourceType;
import jinmen.model.WinResult;

public class GameEngine {

    private final GameState            state   = new GameState();
    private final WinConditionChecker  winChk  = new WinConditionChecker();
    private final DayActionExecutor    dayExec = new DayActionExecutor();

    public GameState getState() { return state; }


    public NightPhase advanceNightStep() {
        NightPhase prev = state.getNightFlow().current();
        NightPhase next = state.getNightFlow().advance();
        log(Type.ACTION, "完成步驟: " + (prev != null ? prev.getDisplayName() : ""));
        return next;
    }

    public void jumpNightStep(NightPhase phase) {
        state.getNightFlow().jumpTo(phase);
    }

    public void engineerShield() {
        state.getCannon().activateImmunity();
        log(Type.ACTION, "工兵隊長啟動防禦砲擊, 本晚免疫砲擊傷害");
    }

    public void engineerRepair(ResourceType target) {
        adjResource(target, +1, "工兵隊長緊急修復");
    }

    public CannonSystem.CannonResult fireCannon() {
        CannonSystem.CannonResult result = state.getCannon().resolve(
                state.getRound(), state.getResources());
        log(Type.CANNON, result.describe());
        checkAndSetWin();
        return result;
    }


    public void enterDay() {
        state.setPhase(GameState.Phase.DAY);
        log(Type.INFO, "進入白天討論與集體行動投票");
    }

    public String executeDayAction(DayAction action,
                                   boolean exileWasCcp,
                                   boolean wasTied,
                                   boolean repairPortHit) {
        if (action == DayAction.MARTIAL_LAW) state.setMartialLaw(true);
        String desc = dayExec.execute(action, state.getResources(),
                exileWasCcp, wasTied, repairPortHit);
        log(Type.VOTE, "集體行動：" + desc);
        checkAndSetWin();
        return desc;
    }


    public void eliminatePlayer(int playerId) {
        state.getRoster().findById(playerId).ifPresent(p -> {
            p.eliminate();
            log(Type.ELIMINATE, p.getName() + "（" + p.getRole().getDisplayName() + "）出局。");
            checkAndSetWin();
        });
    }

    public void revivePlayer(int playerId) {
        state.getRoster().revive(playerId);
        state.getRoster().findById(playerId).ifPresent(p ->
                log(Type.INFO, p.getName() + " 復活。"));
        checkAndSetWin();
    }

    public void toggleSuspect(int playerId) {
        state.getRoster().toggleSuspect(playerId);
    }


    public void adjResource(ResourceType rt, int delta, String reason) {
        int actual = state.getResources().adjust(rt, delta);
        log(actual < 0 ? Type.CANNON : Type.ACTION,
                String.format("%s：%s %+d（剩餘 %d）",
                        reason, rt.getDisplayName(), actual,
                        state.getResources().get(rt)));
        checkAndSetWin();
    }


    public WinResult nextRound() {
        if (state.getRound() >= WinConditionChecker.MAX_ROUNDS) {
            WinResult wr = winChk.checkEndOfGame(state.getResources());
            state.setLatestWinResult(wr);
            log(Type.WIN, "遊戲結束：" + wr.getReason());
            return wr;
        }
        state.setRound(state.getRound() + 1);
        state.setPhase(GameState.Phase.NIGHT);
        state.setMartialLaw(false);
        state.getCannon().resetImmunity();
        state.getNightFlow().reset();
        log(Type.INFO, "=== 第 " + state.getRound() + " 回合開始 ===");
        return WinResult.ongoing();
    }

    public WinResult checkWinNow() {
        return winChk.checkImmediate(
                state.getResources(),
                state.getRoster().allCcpEliminated());
    }


    public void reset() {
        state.reset();
        log(Type.INFO, "=== 遊戲重置, 1949年金門戰役開始 ===");
    }

    private void checkAndSetWin() {
        WinResult wr = winChk.checkImmediate(
                state.getResources(),
                state.getRoster().allCcpEliminated());
        if (wr.isOver()) {
            state.setLatestWinResult(wr);
            log(Type.WIN, "遊戲結束: " + wr.getReason());
        }
    }

    private void log(Type type, String msg) {
        state.getLog().add(new GameEvent(state.getRound(), type, msg));
    }
}
