package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;

import androidx.annotation.Nullable;

class DialogQueue extends ConcurrentLinkedQueue<String> {

    private final String SEPARATOR = "#";

    public DialogQueue() {
        super();
    }

    public String convertToString() {
        if (size() == 0)
            return null;

        StringBuilder sb = new StringBuilder();
        while (size() > 0)
            sb.append(SEPARATOR).append(poll());

        return sb.substring(1).toString();
    }

    public void restoreFromString(@Nullable String dialogQueueStr) {
        if (dialogQueueStr == null)
            return;

        final String[] dialogIds = dialogQueueStr.split(SEPARATOR);
        this.addAll(Arrays.asList(dialogIds));
    }
}
