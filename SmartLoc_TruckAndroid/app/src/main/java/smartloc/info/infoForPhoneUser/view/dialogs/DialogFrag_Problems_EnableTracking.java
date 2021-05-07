package smartloc.info.infoForPhoneUser.view.dialogs;

public class DialogFrag_Problems_EnableTracking extends DialogFrag_Problems {

    public DialogFrag_Problems_EnableTracking() {
        super();
        setParentDialogCall(dialogs::repeatAskEnableTracking);
        setCheckProblemArrCall(appState::checkForTracking);
        dialogs.inject(this);
    }

    @Override
    public String brothersId() {
        return brothersId_EnableTracking(messageFixProblemsId, messageAllFixedId);
    }

    public static String brothersId_EnableTracking(int messageFixProblemsId, int messageAllFixedId) {
        return makeBrothersId(
                DialogFrag_Problems_EnableTracking.class.getName(),
                messageFixProblemsId,
                messageAllFixedId);
    }
}