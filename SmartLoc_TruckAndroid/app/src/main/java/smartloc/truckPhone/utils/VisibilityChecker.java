package smartloc.truckPhone.utils;

import smartloc.truckPhone.main.controller.main.Main;

public class VisibilityChecker {

    private VisibilityChecker() {};

    public static boolean isAppVisible() {
        return Main.getInstance().getIsAppInForeground();
    }

    public static boolean isMainActivityVisible() {
        return Main.getInstance().getIsMainActivityForeground();
    }

    public static boolean isMessageActivityVisible() {
        return Main.getInstance().getIsMessagesActivityForeground();
    }

    public static boolean isAllOrdersActivityVisible() {
        return Main.getInstance().getIsAllOrdersActivityForeground();
    }
}
