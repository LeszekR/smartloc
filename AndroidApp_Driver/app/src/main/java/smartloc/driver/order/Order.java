package smartloc.driver.order;

public class Order {
    private String id;
    private Status status;
    private String trailorType;
    private String cargo;
    private String loadingRefNo;

    public String getId() {
        return id;
    }

    public Status getStatus() {
        return status;
    }

    public String getTrailorType() {
        return trailorType;
    }

    public String getCargo() {
        return cargo;
    }

    public String getLoadingRefNo() {
        return loadingRefNo;
    }
}
