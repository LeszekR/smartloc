package smartloc.truckPhone.netGsmComm.model.packet;

import lombok.Getter;

//==================================================================================================
public enum EPacketTypeToServer {

    ACTIVATE('a', true, true, true),
    CONFIRMED_MESSAGE_RECEPTION('o', true, false, true),
    CONFIRMED_MESSAGE_VIEW('c', true, false, true),
    EVENT_REPORT('e', true, false, true),  // TODO add this symbol to SmartlocProject.xls/wiadomosci
    MESSAGE('w', true, false, true),
    MESSAGE_PART('s', true, false, true),
    MESSAGE_WITH_IMAGE('w', false, true, true),
    POSITION_REPORT('p', false, false, false),
    SMS_MISSING_PARTS_REQUEST('b', true, false, true),
    UNKNOWN('?', false, false, true);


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
