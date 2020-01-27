package smartloc.truckPhone.utils;

import smartloc.truckPhone.main.controller.main.Main;

public class VisibilityChecker {

    private VisibilityChecker() {}

    public static boolean isAppVisible() {
        return Main.getInstance().getIsAppInForeground();
    }

    public static boolean isMainActivityVisible() {
        return Main.getInstance().getIsMainActivityForeground();
    }

    public static boolean isMessagesActivityVisible() {
        return Main.getInstance().getIsMessaggesActivityForeground();
    }

    public static boolean isAllOrdersActivityVisible() {
        return Main.getInstance().getIsAllOrdersActivityForeground();
    }
}
