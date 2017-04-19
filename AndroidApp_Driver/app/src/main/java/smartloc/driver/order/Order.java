package smartloc.driver.order;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.order.entries.Entry;
import smartloc.driver.order.entries.Loading;

public class Order {
    //Data
    private List<Loading> entries; // TODO: change to Entry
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

    public List<Loading> getEntries() { // TODO: change to Entry
        return entries;
    }

    public Order() {
    }

    public Order(int revision,
                 String orderID,
                 Status status,
                 String trailorType,
                 String cargo,
                 String loadingRefNo,
                 String extraInfo,
                 List<Loading> entries) { // TODO: change to Entry
        this.revision = revision;
        this.orderID = orderID;
        this.status = status;
        this.trailorType = trailorType;
        this.cargo = cargo;
        this.loadingRefNo = loadingRefNo;
        this.extraInfo = extraInfo;
        this.entries = entries;
    }

    public void addToInterface(StringBuilder sb) {
        sb.append("<body style='margin: 0; font-size: 18pt;'>");
        {
            //Order ID
            sb.append("<div style='background-color: lightgray; border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(Util.translate(R.string.order) + ' ' + orderID);
                sb.append("<br/>");

                sb.append(status.translated());
            }
            sb.append("</div>");

            //Trailor type
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(Util.translate(R.string.trailor_type) + ':');
                sb.append("<br/>");

                sb.append(trailorType);
            }
            sb.append("</div>");

            //Cargo
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(Util.translate(R.string.cargo) + ':');
                sb.append("<br/>");

                sb.append(cargo);
            }
            sb.append("</div>");

            //Loading ref no
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(Util.translate(R.string.loading_ref_no) + ':');
                sb.append("<br/>");

                sb.append(loadingRefNo);
            }
            sb.append("</div>");

            //Extra info
            if( extraInfo != null && !extraInfo.isEmpty() ) {
                sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
                {
                    sb.append(Util.translate(R.string.extra_info) + ':');
                    sb.append("<br/>");

                    sb.append(extraInfo);
                }
                sb.append("</div>");
            }

            //Entries
            for (Entry entry : entries) {
                entry.addToInterface(sb);
            }
        }
        sb.append("</body>");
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
