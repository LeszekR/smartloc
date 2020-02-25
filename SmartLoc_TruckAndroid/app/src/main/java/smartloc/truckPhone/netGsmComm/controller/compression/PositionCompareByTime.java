package smartloc.truckPhone.netGsmComm.controller.compression;

import java.util.Comparator;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.tracking.model.Position;


//==================================================================================================
/**
 * <br>
 * Enables sorting packets held in MainStorage by time.
 * <br><br>
 * Created by Leszek Rudnicki on 2017-10-11.
 */
@Singleton
public class PositionCompareByTime implements Comparator<Position> {



    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PositionCompareByTime () {}


    // COMPARATOR
    //==============================================================================================
     @Override
    public int compare(@NonNull Position p1, @NonNull Position p2) {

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
