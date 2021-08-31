package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.Nullable;

public class DialogFrag_Problems_EnableTracking extends DialogFrag_Problems {

    public DialogFrag_Problems_EnableTracking() {
        super();
        setParentDialogCall(dialogs::repeatAskEnableTracking);
        setCheckProblemArrCall(appState::checkForTracking);
    }

    @Override
    public String brothersId() {
        return brothersId_EnableTracking(messageFixProblemsId, messageAllFixedId);
    }

    public static String brothersId_EnableTracking(int messageFixProblemsId, @Nullable Integer messageAllFixedId) {
        return makeBrothersId(
                DialogFrag_Problems_EnableTracking.class.getName(),
                messageFixProblemsId,
                messageAllFixedId);
    }
}