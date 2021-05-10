package smartloc.truckphone.netGsmComm.model;


import lombok.Getter;
import lombok.Setter;

public class BinaryDataWrapper {

    @Setter
    @Getter
    private String name;
    @Setter
    @Getter
    private byte[] data;
    @Getter
    private final String filename;

    public BinaryDataWrapper(String name, String filename, byte[] data) {
        this.name = name;
        this.filename = filename;
        this.data = data;
    }
}
