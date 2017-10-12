package smartloc.driver.communication.compression;

import java.util.Comparator;

import smartloc.driver.communication.packet.Packet;
import smartloc.driver.tracking.trackingTools.Position;


//==================================================================================================
/**
 * <br>
 * Enables sorting packets held in PersistentData by time.
 * <br><br>
 * Created by Leszek on 2017-10-11.
 */
public class PositionCompareByTime implements Comparator<Position> {


    // COMPARATOR
    //==============================================================================================
     @Override
    public int compare(Position p1, Position p2) {

        long time1 = Long.parseLong(p1.getTime());
        long time2 = Long.parseLong(p2.getTime());

        if (time1 > time2)
            return 1;
        else if (time1 < time2)
            return -1;
        else
            return 0;
    }
}
