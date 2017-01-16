package smartloc.driver.talk;

public enum MessageTypeToServer {
    Unknown('?'),
    ReportPosition('a');

    //Data
    private char ID;

    //Getters
    public char GetID() {
        return ID;
    }

    private MessageTypeToServer(char ID) {
        this.ID = ID;
    }
}
