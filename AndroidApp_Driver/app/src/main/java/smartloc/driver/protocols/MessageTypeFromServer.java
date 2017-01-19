package smartloc.driver.protocols;

public enum MessageTypeFromServer {
    UNKNOWN('?'),
    TEXT_MESSAGE('a'),
    TEXT_MESSAGE_PART('b'),
    ACTIVATION('c'),
    SPECIFIC_REQUEST('d'),
    CONFIRMED_RECEPTION('e'),
    CONFIRMED_VIEW('f'),
    MISSING_SMS_PARTS_REQUEST('g');

    //Data
    private char ID;

    //Getters
    public char getID() {
        return ID;
    }

    MessageTypeFromServer(char ID) {
        this.ID = ID;
    }

    public static MessageTypeFromServer ofID(char ID) {
        for(MessageTypeFromServer messageType : MessageTypeFromServer.values()) {
            if(messageType.getID() == ID)
                return messageType;
        }

        return MessageTypeFromServer.UNKNOWN;
    }
}
