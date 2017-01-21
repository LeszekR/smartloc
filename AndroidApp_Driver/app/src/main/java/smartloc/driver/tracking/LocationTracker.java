package smartloc.driver.tracking;

import android.location.Location;

public interface LocationTracker {
    void start();

    void stop();

    boolean hasLocation();

    boolean hasPossiblyStaleLocation();

    Location getLocation();

    Location getPossiblyStaleLocation();
}
