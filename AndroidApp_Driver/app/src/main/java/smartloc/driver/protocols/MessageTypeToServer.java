package smartloc.driver.protocols;

public enum MessageTypeToServer {
    Unknown('?'),
    ReportPosition('p');

    //Data
    private char ID;

    //Getters
    public char getID() {
        return ID;
    }

    private MessageTypeToServer(char ID) {
        this.ID = ID;
    }
}
