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

    @Getter FragmentActivity activity;


    @Inject
    public VisibilityChecker() {
    }

    public void startVisibility(@NotNull FragmentActivity activity) {
        activityReferences++;
        this.activity = activity;
    }

    public void stopVisibility(@NotNull Activity activity) {
        isActivityChangingConfiguration = activity.isChangingConfigurations();

        this.activity = null;

        if (isActivityChangingConfiguration)
            return;

        activityReferences--;
    }

    public boolean isAppVisible() {
        return activityReferences > 0 && !isActivityChangingConfiguration;
    }

    public boolean isActivityVisible(@NotNull Class<?> activityClass){
        if (activity == null)
            return false;

        return activityClass.isAssignableFrom(activity.getClass());
    }
}
