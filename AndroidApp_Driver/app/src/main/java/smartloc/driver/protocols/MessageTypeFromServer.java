package smartloc.driver.protocols;

public enum MessageTypeFromServer {
    UNKNOWN('?');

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
