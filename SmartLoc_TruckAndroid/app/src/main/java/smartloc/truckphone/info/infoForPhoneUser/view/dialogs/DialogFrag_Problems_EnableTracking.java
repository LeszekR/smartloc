package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.Nullable;

import smartloc.truckphone.features.tracking.controller.LocTracker;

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

    /**
     * Since {@link LocTracker#releasePacketsWaitingForLocation(smartloc.truckphone.globals.components.model.ProblemArr)} can be called multiple times
     * in a row we do not want it to torture the user with repeating dialog asking them to fix
     * location problems.
     * @return
     */
    @Override
    public boolean dropWaitingBrothers() {
        return true;
    }

    public static String brothersId_EnableTracking(int messageFixProblemsId, @Nullable Integer messageAllFixedId) {
        return makeBrothersId(
                DialogFrag_Problems_EnableTracking.class.getName(),
                messageFixProblemsId,
                messageAllFixedId);
    }
}