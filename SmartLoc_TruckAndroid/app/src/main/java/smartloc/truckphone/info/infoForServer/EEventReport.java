package smartloc.truckphone.info.infoForServer;

import lombok.Getter;

public enum EEventReport {

    // TODO 9: create PHP functions in server to process EventReport messages from phone

    APP_START("ab"),
    APP_STOP("ae"),
    GEOFENC_IN("gi"),
    GEOFENC_RECEIVED("gr"),
    LOCATING_OFF("le"),
    LOCATING_ON("lb"),
    LOCATING_UNAVAILABLE("lu"),
    MESSAGE_READ("mr"),
    MESSAGE_RECEIVED("mv"),
    ORDER_READ("or"),
    ORDER_RECEIVED("ov"),
    RODO_ACCEPT("ra"),
    RODO_DENY("rd"),
    TRACKING_OFF("te"),
    TRACKING_ON("tb");

    @Getter
    private final String symbol;

    EEventReport(String symbol) {
        this.symbol = symbol;
    }
}
