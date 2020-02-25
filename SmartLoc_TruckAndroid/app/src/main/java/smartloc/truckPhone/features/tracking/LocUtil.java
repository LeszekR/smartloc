//package smartloc.truckPhone.features.tracking;
//
//import android.location.Location;
//
//import javax.inject.Inject;
//import javax.inject.Singleton;
//
//import androidx.annotation.NonNull;
//import smartloc.truckPhone.features.tracking.model.Position;
//import smartloc.truckPhone.features.tracking.model.PositionFactory;
//import smartloc.truckPhone.netGsmComm.controller.compression.CompressorTools;
//import smartloc.truckPhone.utils.Util;
//
////==================================================================================================
//@Singleton
//public class LocUtil {
//
//
//    private PositionFactory positionFactory;
//    private Util util;
//
//
//    // CONSTRUCTOR
//    // =============================================================================================
//    @Inject
//    public LocUtil(
//            @NonNull Util util,
//            @NonNull PositionFactory positionFactory) {
//
//        this.positionFactory = positionFactory;
//        this.util = util;
//    }
//
//
//    // =============================================================================================
//    public Position getPosition(Location location, boolean fullTimestamp) {
//        if (location != null)
//            return new Position(location, fullTimestamp);
//        else {
//            // We have no position therefore we only record time
//            String time = CompressorTools.shortenTimestampStr(String.valueOf(util.getCurrentTimestamp()));
//            return new Position(time, "", "");
//        }
//    }
//}
