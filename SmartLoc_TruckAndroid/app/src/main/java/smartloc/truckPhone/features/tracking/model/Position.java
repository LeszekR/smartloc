package smartloc.truckPhone.features.tracking.model;

import lombok.AllArgsConstructor;
import lombok.Getter;


//==================================================================================================
@AllArgsConstructor
public final class Position {

    @Getter private String time;
    @Getter private String longitude;
    @Getter private String latitude;
}
