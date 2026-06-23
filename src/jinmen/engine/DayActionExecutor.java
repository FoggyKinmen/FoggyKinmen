package jinmen.engine;

import jinmen.model.DayAction;
import jinmen.model.ResourcePool;
import jinmen.model.ResourceType;

public class DayActionExecutor {

    public String execute(DayAction action,
                          ResourcePool res,
                          boolean exileWasCcp,
                          boolean wasTied,
                          boolean repairPortHit) {
        return switch (action) {
            case BUILD_TUNNEL -> {
                res.adjust(ResourceType.DEFENSE, +1);
                res.adjust(ResourceType.FOOD,    -1);
                yield "修築坑道：防禦+1，糧食-1";
            }
            case DISTRIBUTE_FOOD -> {
                res.adjust(ResourceType.MORAL, +1);
                res.adjust(ResourceType.FOOD,  -1);
                yield "發放糧食：民心+1，糧食-1";
            }
            case INTELLIGENCE_CHECK -> {
                if (wasTied) yield "情報清查：平票，需重新投票，本次無效。";
                if (exileWasCcp) {
                    res.adjust(ResourceType.MORAL, +1);
                    yield "情報清查：放逐共匪！民心+1（教師額外加一項資源+1）";
                } else {
                    res.adjust(ResourceType.MORAL, -1);
                    yield "情報清查：放逐金門守軍，民心-1。";
                }
            }
            case MARTIAL_LAW -> {
                res.adjust(ResourceType.FOOD,    -1);
                res.adjust(ResourceType.DEFENSE, -1);
                yield "實施戒嚴：糧食-1，防禦-1（電台廣播與暗殺今晚癱瘓）";
            }
            case REPAIR_PORT -> {
                res.adjust(ResourceType.FOOD, +1);
                if (repairPortHit) {
                    res.adjust(ResourceType.DEFENSE, -1);
                    yield "搶修港口：糧食+1，但觸發砲擊，額外防禦-1。";
                }
                yield "搶修港口：糧食+1。";
            }
            case HOLD -> "保持現狀：無效果。";
        };
    }
}