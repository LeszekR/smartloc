package smartloc.truckphone.utils.debugTools;

import java.util.Comparator;

import androidx.annotation.NonNull;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;


/**
 * <br>
 * Enables sorting packets held in MainStorage by time.
 * <br><br>
 * Created by Leszek on 2017-10-11.
 */
public class PacketCompareByTime implements Comparator<PacketToServer> {


     @Override
    public int compare(@NonNull PacketToServer p1, @NonNull PacketToServer p2) {

        long time1 = Long.parseLong(p1.getVars().get(0));
        long time2 = Long.parseLong(p2.getVars().get(0));

        if (time1 > time2)
            return 1;
        else if (time1 < time2)
            return -1;
        else
            return 0;
    }
}
