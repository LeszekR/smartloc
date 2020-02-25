package smartloc.truckPhone.netGsmComm.model.packet;

import lombok.Getter;

//==================================================================================================
public enum EPacketTypeToServer {

    UNKNOWN('?', false, false, true),
    ACTIVATE('a', true, true, true),
    CONFIRMED_MESSAGE_RECEPTION('o', true, false, true),
    CONFIRMED_MESSAGE_VIEW('c', true, false, true),
    SMS_MISSING_PARTS_REQUEST('b', true, false, true),
    POSITION_REPORT('p', false, false, false),
    MESSAGE('w', true, false, true),
    MESSAGE_PART('s', true, false, true),
    MESSAGE_WITH_IMAGE('w', false, true, true);


    @Getter private char symbol;
    @Getter private boolean canBeSentViaSms;
    @Getter private boolean hasToBeSentIndividually;
    @Getter private boolean fullTimestamp;


    // Constructor
    //==============================================================================================
    EPacketTypeToServer(
            char symbol,
            boolean canBeSentViaSms,
            boolean hasToBeSentIndividually,
            boolean fullTimestamp) {

        this.symbol = symbol;
        this.canBeSentViaSms = canBeSentViaSms;
        this.hasToBeSentIndividually = hasToBeSentIndividually;
        this.fullTimestamp = fullTimestamp;
    }
}
