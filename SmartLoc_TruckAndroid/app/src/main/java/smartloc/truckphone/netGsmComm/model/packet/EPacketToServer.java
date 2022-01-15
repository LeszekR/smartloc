package smartloc.truckphone.netGsmComm.model.packet;

import org.jetbrains.annotations.NotNull;

import lombok.Getter;

public enum EPacketToServer {

    ACTIVATE('a', true, true, true),
    CONFIRMED_MESSAGE_RECEPTION('o', true, false, true),
    CONFIRMED_MESSAGE_VIEW('c', true, false, true),
    EVENT_REPORT('e', true, false, true),  // TODO 9: add this symbol to SmartlocProject.xls/wiadomosci
    MESSAGE('w', true, false, true),
    MESSAGE_PART('s', true, false, true),
    MESSAGE_WITH_IMAGE('w', false, true, true),
    POSITION_REPORT('p', false, false, false),
    SMS_MISSING_PARTS_REQUEST('b', true, false, true),
    UNKNOWN('?', false, false, true);


    @Getter private final char symbol;
    @Getter private final boolean canBeSentViaSms;
    @Getter private final boolean hasToBeSentIndividually;
    @Getter private final boolean fullTimestamp;

    EPacketToServer(
            char symbol,
            boolean canBeSentViaSms,
            boolean hasToBeSentIndividually,
            boolean fullTimestamp) {

        this.symbol = symbol;
        this.canBeSentViaSms = canBeSentViaSms;
        this.hasToBeSentIndividually = hasToBeSentIndividually;
        this.fullTimestamp = fullTimestamp;
    }

    @NotNull
    public static EPacketToServer ofSymbol(char symbol) {
        for (EPacketToServer packetType : values())
            if (packetType.getSymbol() == symbol)
                return packetType;
        return UNKNOWN;
    }
}
