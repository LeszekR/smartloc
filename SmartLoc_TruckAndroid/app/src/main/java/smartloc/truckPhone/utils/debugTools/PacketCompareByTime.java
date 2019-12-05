package smartloc.truckPhone.utils.debugTools;

import android.support.annotation.NonNull;

import java.util.Comparator;

import smartloc.truckPhone.netGsmComm.model.packet.Packet;


//==================================================================================================
/**
 * <br>
 * Enables sorting packets held in StorageMain by time.
 * <br><br>
 * Created by Leszek on 2017-10-11.
 */
public class PacketCompareByTime implements Comparator<Packet> {


    // COMPARATOR
    //==============================================================================================
     @Override
    public int compare(@NonNull Packet p1, @NonNull Packet p2) {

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
