package smartloc.driver.order;

import java.util.Random;
import java.util.Vector;
import android.widget.TextView;

import smartloc.driver.Util;
import smartloc.driver.R;
import smartloc.driver.order.entries.*;

public class Order {
    //Data
    private Vector<Entry> entries = new Vector<Entry>();
    private String id;
    private Status status;
    private String trailorType;
    private String cargo;
    private String loadingRefNo;

    public static Order Example_Current() {
        Random random = new Random();

        Order order = new Order();

        order.id = String.valueOf(Math.abs(random.nextInt()) % 1000000);
        order.status = Status.Current;
        order.trailorType = "plandeka abc abc";
        order.cargo = "26 palet, środki chemiczne, abc, abc, qwert, abc";
        order.loadingRefNo = "8615A / 900 - 300m / 400 m / 632 a / 924 c";

        Loading loading1 = new Loading();

        order.entries.add(loading1);

        return order;
    }

    public static Order Example_ForLater() {
        Order order = Example_Current();
        order.status = Status.ForLater;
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

    public void AddToInterface(TextView textView) {
        textView.append(Util.translate(R.string.order) + ' ' + id);
        textView.append('\n' + status.translated());
        textView.append("\n_____________");

        for( Entry entry : entries ) {
            entry.AddToInterface(textView);
        }
    }
}
