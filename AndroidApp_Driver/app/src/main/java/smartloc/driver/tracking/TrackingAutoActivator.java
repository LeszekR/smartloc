package smartloc.driver.tracking;

import android.widget.Toast;

import com.google.android.gms.tagmanager.TagManagerApiImpl;

import java.util.Date;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.activities.BaseActivity;
import smartloc.driver.persistentData.PersistentData;

public class TrackingAutoActivator {
    public void update() {
        PersistentData persistentData = Main.getInstance().getPersistentData();
        Date activateDate = persistentData.getTrackingAutoActivatorDate();

        if( activateDate != null ) {
            Date now = new Date();

            if( activateDate.before(now) ) {
                TrackingUtility.startTracking();
                disable();

                BaseActivity currentActivity = BaseActivity.getCurrentActivity();
                if( currentActivity != null )
                    Toast.makeText(currentActivity, Util.translate(R.string.tracking_auto_activated), Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void activateAfter(int hours, int minutes) {
        Date activateDate = new Date();

        activateDate.setTime(activateDate.getTime()
                + minutes * 1000 * 60
                + hours * 1000 * 60 * 60);

        Main.getInstance().getPersistentData().setTrackingAutoActivatorDate(activateDate);
    }

    public void disable() {
        Main.getInstance().getPersistentData().setTrackingAutoActivatorDate(null);
    }
}
