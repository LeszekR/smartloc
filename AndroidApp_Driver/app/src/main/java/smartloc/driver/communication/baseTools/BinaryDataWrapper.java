package smartloc.driver.communication.baseTools;

public class BinaryDataWrapper {
    private String name;
    private String filename;
    private byte[] data;

    public BinaryDataWrapper(String name, String filename, byte[] data){
        this.name = name;
        this.filename = filename;
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public byte[] getData() {
        return data;
    }

    public String getFilename() { return filename; }

    public void setName(String name) {
        this.name = name;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public void setFilename(String filename) { this.filename = filename; }
}
