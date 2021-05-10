package smartloc.truckphone.features.tracking.model;

import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
public final class Position {

    @Getter private final String time;
    @Getter private final String longitude;
    @Getter private final String latitude;
}
