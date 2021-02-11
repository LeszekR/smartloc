package smartloc.globals.utils;

import android.app.Activity;

import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.Getter;
import smartloc.features.messages.view.ActvMessages;
import smartloc.features.messages.view.ActvMessagesQuick;
import smartloc.features.orders.view.ActvOrderCurrent;
import smartloc.features.orders.view.ActvOrdersAll;
import smartloc.main.view.ActvMain;


// ==================================================================================================
@Singleton
public class VisibilityChecker {

    // Internal variables to track application and activity visibility
    @Getter private int activityReferences = 0;
    @Getter private boolean isActivityChangingConfiguration = false;
    @Getter private boolean isAppVisible = false;
    @Getter private boolean isMainActivityVisible = false;
    @Getter private boolean isMessagesActivityVisible = false;
    @Getter private boolean isAllOrdersActivityVisible = false;
    @Getter private boolean isCurrentOrderActivityVisible = false;
    @Getter private boolean isQuickMessagesActivityVisible = false;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public VisibilityChecker() {
    }


    // ==============================================================================================
    public void startVisibility(Activity activity) {
        if (++activityReferences == 1 && !isActivityChangingConfiguration())
            isAppVisible = true;

        if (activity instanceof ActvMain)
            isMainActivityVisible = true;
        else if (activity instanceof ActvMessages)
            isMessagesActivityVisible = true;
        else if (activity instanceof ActvOrdersAll)
            isAllOrdersActivityVisible = true;
        else if (activity instanceof ActvOrderCurrent)
            isCurrentOrderActivityVisible = true;
        else if (activity instanceof ActvMessagesQuick)
            isQuickMessagesActivityVisible = true;
    }

    public void stopVisibility(Activity activity) {
        isActivityChangingConfiguration = activity.isChangingConfigurations();

        if (isActivityChangingConfiguration)
            return;

        if (--activityReferences == 0)
            isAppVisible = false;

        if (activity instanceof ActvMain)
            isMainActivityVisible = false;
        else if (activity instanceof ActvMessages)
            isMessagesActivityVisible = false;
        else if (activity instanceof ActvOrdersAll)
            isAllOrdersActivityVisible = false;
        else if (activity instanceof ActvOrderCurrent)
            isCurrentOrderActivityVisible = false;
        else if (activity instanceof ActvMessagesQuick)
            isQuickMessagesActivityVisible = false;
    }
}
