package smartloc.truckphone.main.controller.main;

import android.app.Activity;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.fragment.app.FragmentActivity;
import lombok.Getter;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;


@Singleton
public class VisibilityChecker {

    private int activityReferences = 0;
    private boolean isActivityChangingConfiguration = false;
    private boolean isGoneToBackground = true;

    @Getter private static FragmentActivity currentActivity;


    @Inject
    public VisibilityChecker() {}

    public void startVisibility(@NotNull FragmentActivity activity) {
        activityReferences++;
        currentActivity  = activity;
    }

    public void stopVisibility(@NotNull Activity activity) {
        isActivityChangingConfiguration = activity.isChangingConfigurations();

        currentActivity = null;

        if (isActivityChangingConfiguration)
            return;

        activityReferences--;
        isGoneToBackground = true;
    }

    /**
     * Allows the app to trigger showing all pending dialogs on coming back from background.
     * <br><br>This may be necessary if some dialogs have been scheduled while the app was in background
     * (like {@link Reminders}) or some dialogs did not make it to front from
     * {@link Dialogs#dialogQueue} in time before the app went to background and now need to
     * be shown as soon as the app comes back.
     * <br><br>Reads <tt>true</tt> only once and sets flag <tt>isGoneToBackground=false</tt>.
     * The flag will be set to <tt>true</tt> next time the app goes to background.
     */
    public boolean wasGoneToBackground() {
        boolean comingBack = isGoneToBackground;
        isGoneToBackground = false;
        return comingBack;
    }

    public boolean isAppVisible() {
        return activityReferences > 0 && !isActivityChangingConfiguration;
    }

    public boolean isActivityVisible(@NotNull Class<?> activityClass){
        if (currentActivity == null)
            return false;

        return activityClass.isAssignableFrom(currentActivity.getClass());
    }
}
