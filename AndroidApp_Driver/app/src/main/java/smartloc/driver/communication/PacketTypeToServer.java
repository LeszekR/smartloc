package smartloc.driver.communication;

public enum PacketTypeToServer {
    UNKNOWN('?', false, false),
    TEXT_MESSAGE('w', true, false),
    TEXT_AND_IMAGE_MESSAGE('z', false, false),
    REPORT_POSITION('p', false, false),
    CONFIRMED_TEXT_MESSAGE_RECEPTION('o', true, false),
    CONFIRMED_TEXT_MESSAGE_VIEW('c', true, false),
    TEXT_MESSAGE_PART('s', true, false),
    MISSING_SMS_PARTS_REQUEST('b', true, false),
    ACTIVATE('a', true, true);

    //Data
    private char symbol;
    private boolean canBeSentViaSms;
    private boolean hasToBeSentIndividually;

    PacketTypeToServer(char symbol, boolean canBeSentViaSms, boolean hasToBeSentIndividually) {
        this.symbol = symbol;
        this.canBeSentViaSms = canBeSentViaSms;
        this.hasToBeSentIndividually = hasToBeSentIndividually;
    }

    static PacketTypeToServer ofSymbol(char symbol) {
        for (PacketTypeToServer packetType : PacketTypeToServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }

        return PacketTypeToServer.UNKNOWN;
    }

    //Getters
    public char getSymbol() {
        return symbol;
    }

    boolean getCanBeSentViaSms() {
        return canBeSentViaSms;
    }

    boolean getHasToBeSentIndividually() {
        return hasToBeSentIndividually;
    }
}
