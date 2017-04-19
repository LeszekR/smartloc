package smartloc.driver.order;

import java.util.ArrayList;
import java.util.List;

import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.entries.Entry;

public class Order {
    //Data
    private List<Entry> entries = new ArrayList<>();
    private int revision; // unique
    private String orderID;
    private Status status;
    private String trailorType;
    private String cargo;
    private String loadingRefNo;
    private String extraInfo;

    public int getRevision() {
        return revision;
    }

    public String getOrderID() {
        return orderID;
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

    public String getExtraInfo() {
        return extraInfo;
    }

    public Order(int revision, String orderID, Status status, String trailorType, String cargo, String loadingRefNo, String extraInfo) {
        this.revision = revision;
        this.orderID = orderID;
        this.status = status;
        this.trailorType = trailorType;
        this.cargo = cargo;
        this.loadingRefNo = loadingRefNo;
        this.extraInfo = extraInfo;
    }

    public void addToInterface(StringBuilder sb) {
        sb.append(Util.translate(R.string.order) + ' ' + orderID);
        sb.append('\n' + status.translated());
        sb.append('\n' + trailorType);
        sb.append('\n' + cargo);
        sb.append('\n' + loadingRefNo);
        sb.append('\n' + extraInfo);

        for (Entry entry : entries) {
            entry.addToInterface(sb);
        }
    }

    @Override
    public boolean equals(Object other) {
        if( !(other instanceof Order) )
            return false;

        return revision == ((Order)other).revision;
    }

    @Override
    public int hashCode() {
        return revision;
    }
}
