package smartloc.truckphone.features.orders.model;

import java.util.List;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckphone.features.orders.model.orderElements.Entry;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.R;

public class Order {

    //Data
    private List<Entry> entries;
    private int revision; // unique
    private String orderID;
    private OrderStatus orderStatus;
    private String trailerType;
    private String cargo;
    private String loadingRefNo;
    private String extraInfo;
    private boolean read;
    // TODO 9: correct temporary fields loadingDate, unloadingDate - now added for AppState tests ORDER_ON_TRACKING_OFF
    @Setter @Getter private long loadingDate;
    @Setter @Getter private long unloadingDate;
    @Setter @Getter private boolean unloaded;


    private Util util;

    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public Order(@NonNull Util util) {
        this.util = util;
    }

    public Order(int revision,
                 String orderID,
                 OrderStatus orderStatus,
                 String trailerType,
                 String cargo,
                 String loadingRefNo,
                 String extraInfo,
                 List<Entry> entries) {
        this.revision = revision;
        this.orderID = orderID;
        this.orderStatus = orderStatus;
        this.trailerType = trailerType;
        this.cargo = cargo;
        this.loadingRefNo = loadingRefNo;
        this.extraInfo = extraInfo;
        this.entries = entries;
    }

    public int getRevision() {
        return revision;
    }

    public String getOrderID() {
        return orderID;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public String getTrailerType() {
        return trailerType;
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

    public List<Entry> getEntries() {
        return entries;
    }

    public boolean wasRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public void addToInterface(@NonNull StringBuilder sb, boolean compact) {
        //Order ID and orderStatus
        sb.append("<div style='background-color: ").append(orderStatus.colorHtml()).append("; border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append(util.translate(R.string.order)).append(' ').append(orderID);

            //OrderStatus
            if (!compact) {
                sb.append("<br/>");
                sb.append(orderStatus.translated());
            }
        }
        sb.append("</div>");

        if (!compact) {
            //Trailor type
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(util.translate(R.string.trailer_type)).append(':');
                sb.append("<br/>");

                sb.append(trailerType);
            }
            sb.append("</div>");

            //Cargo
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(util.translate(R.string.cargo)).append(':');
                sb.append("<br/>");

                sb.append(cargo);
            }
            sb.append("</div>");

            //Loading ref no
            sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
            {
                sb.append(util.translate(R.string.loading_ref_no)).append(':');
                sb.append("<br/>");

                sb.append(loadingRefNo);
            }
            sb.append("</div>");

            //Extra info
            if (extraInfo != null && !extraInfo.isEmpty()) {
                sb.append("<div style='border-bottom: 1px solid gray; padding: 10px;'>");
                {
                    sb.append(util.translate(R.string.extra_info)).append(':');
                    sb.append("<br/>");

                    sb.append(extraInfo);
                }
                sb.append("</div>");
            }
        }

        //Entries
        for (Entry entry : entries) {
            entry.addToInterface(sb, compact, this);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Order))
            return false;

        return revision == ((Order) other).revision;
    }

    @Override
    public int hashCode() {
        return revision;
    }
}
