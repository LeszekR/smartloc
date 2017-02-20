package smartloc.driver.protocols;

public enum MessageTypeFromServer {
    UNKNOWN('?'),
    ACTIVATION('a'),
    TEXT_MESSAGE('w'),
    TEXT_AND_IMAGE_MESSAGE('z'),
    SPECIFIC_REQUEST('k'),
    CONFIRMED_RECEPTION('o'),
    CONFIRMED_VIEW('c'),
    TEXT_MESSAGE_PART('s'),
    MISSING_SMS_PARTS_REQUEST('b');

    //Data
    private char symbol;

    //Getters
    public char getSymbol() {
        return symbol;
    }

    MessageTypeFromServer(char symbol) {
        this.symbol = symbol;
    }

    public static MessageTypeFromServer ofSymbol(char symbol) {
        for(MessageTypeFromServer messageType : MessageTypeFromServer.values()) {
            if(messageType.getSymbol() == symbol)
                return messageType;
        }

        return MessageTypeFromServer.UNKNOWN;
    }
}
