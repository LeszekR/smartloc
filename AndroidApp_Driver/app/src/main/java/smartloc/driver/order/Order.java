package smartloc.driver.order;

import java.util.Vector;
import android.app.Activity;

import smartloc.driver.order.entries.Entry;

public class Order {
    private Vector<Entry> entries;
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

    public void AddToInterface(Activity activity) {
        for( Entry entry : entries ) {
            entry.AddToInterface(activity);
        }
    }
}
