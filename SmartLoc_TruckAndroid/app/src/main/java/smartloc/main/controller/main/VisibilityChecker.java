package smartloc.main.controller.main;

import android.app.Activity;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.fragment.app.FragmentActivity;
import lombok.Getter;


@Singleton
public class VisibilityChecker {

    private int activityReferences = 0;
    private boolean isActivityChangingConfiguration = false;
//    @Getter private boolean isAppVisible = false;
//    @Getter private boolean isMainActivityVisible = false;
//    @Getter private boolean isMessagesActivityVisible = false;
//    @Getter private boolean isAllOrdersActivityVisible = false;
//    @Getter private boolean isCurrentOrderActivityVisible = false;
//    @Getter private boolean isQuickMessagesActivityVisible = false;
//
    @Getter FragmentActivity activity;


    @Inject
    public VisibilityChecker() {
    }

    public void startVisibility(@NotNull FragmentActivity activity) {
        activityReferences++;
        this.activity = activity;

//        if (activity instanceof ActvMain)
//            isMainActivityVisible = true;
//        else if (activity instanceof ActvMessages)
//            isMessagesActivityVisible = true;
//        else if (activity instanceof ActvOrdersAll)
//            isAllOrdersActivityVisible = true;
//        else if (activity instanceof ActvOrderCurrent)
//            isCurrentOrderActivityVisible = true;
//        else if (activity instanceof ActvMessagesQuick)
//            isQuickMessagesActivityVisible = true;
    }

    public void stopVisibility(@NotNull Activity activity) {
        isActivityChangingConfiguration = activity.isChangingConfigurations();

        this.activity = null;

        if (isActivityChangingConfiguration)
            return;

        activityReferences--;

//        if (--activityReferences == 0)
//            isAppVisible = false;
//
//        if (activity instanceof ActvMain)
//            isMainActivityVisible = false;
//        else if (activity instanceof ActvMessages)
//            isMessagesActivityVisible = false;
//        else if (activity instanceof ActvOrdersAll)
//            isAllOrdersActivityVisible = false;
//        else if (activity instanceof ActvOrderCurrent)
//            isCurrentOrderActivityVisible = false;
//        else if (activity instanceof ActvMessagesQuick)
//            isQuickMessagesActivityVisible = false;
    }

    public boolean isAppVisible() {
        return !(activityReferences > 0 && !isActivityChangingConfiguration);
    }

    public boolean isActivityVisible(@NotNull Class<?> activityClass){
        if (activity == null)
            return false;

        return activityClass.isAssignableFrom(activity.getClass());
    }
}
