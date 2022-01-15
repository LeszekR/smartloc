package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;

import androidx.annotation.Nullable;
import smartloc.truckphone.globals.configuration.StringConstants;

public class DialogQueue extends ConcurrentLinkedQueue<String> {

    public DialogQueue() {
        super();
    }

    public String convertToString() {
        if (size() == 0)
            return null;

        StringBuilder sb = new StringBuilder();
        for (String s : this)
            sb.append(StringConstants.SAVED_LIST_SEPARATOR).append(s);

        return sb.substring(1);
    }

    public void restoreFromString(@Nullable String dialogQueueStr) {
        if (dialogQueueStr == null)
            return;

        final String[] dialogIds = dialogQueueStr.split(StringConstants.SAVED_LIST_SEPARATOR);
        this.addAll(Arrays.asList(dialogIds));
    }
}
