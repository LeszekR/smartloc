package smartloc.truckPhone.features.tracking;

import android.location.Location;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.controller.compression.CompressorTools;
import smartloc.truckPhone.utils.Util;

//==================================================================================================
@Singleton
public class LocUtil {

    @Inject
    public LocUtil() {}

    public Position getPosition(Location location) {
        if (location != null)
            return new Position(location, false);
        else {
            // We have no position therefore we only record time
            String time = CompressorTools.shortenTimestampStr(String.valueOf(Util.getCurrentTimestamp()));
            return new Position(time, "", "");
        }
    }
}
