package smartloc.driver.order;

import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.entries.Entry;
import smartloc.driver.order.entries.Loading;

public class Order {
    //Data
    private List<Entry> entries = new ArrayList<>();
    private String id;
    private Status status;
    private String trailorType;
    private String cargo;
    private String loadingRefNo;

    public static Order example_Current() {
        Random random = new Random();

        Order order = new Order();

        order.id = String.valueOf(Math.abs(random.nextInt()) % 1000000);
        order.status = Status.CURRENT;
        order.trailorType = "plandeka abc abc";
        order.cargo = "26 palet, środki chemiczne, abc, abc, qwert, abc";
        order.loadingRefNo = "8615A / 900 - 300m / 400 m / 632 a / 924 c";

        Loading loading1 = new Loading();

        order.entries.add(loading1);

        return order;
    }

    public static Order example_ForLater() {
        Order order = example_Current();
        order.status = Status.FOR_LATER;
        return order;
    }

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

    public void addToInterface(TextView textView) {
        textView.append(Util.translate(R.string.order) + ' ' + id);
        textView.append('\n' + status.translated());
        textView.append("\n_____________");

        for (Entry entry : entries) {
            entry.addToInterface(textView);
        }
    }
}
