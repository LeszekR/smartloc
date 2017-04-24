package smartloc.driver.order.entries;

public class Entry {
    public void addToInterface(StringBuilder sb) {
        //Title
        sb.append("<div style='background-color: lightgray; border-bottom: 1px solid gray; padding: 10px;'>");
        {
            sb.append("" + getClass());
            // TODO
        }
        sb.append("</div>");
    }
}
