package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.Nullable;

import smartloc.truckphone.features.tracking.controller.LocTracker;

public class DialogFrag_Problems_EnableTracking extends DialogFrag_Problems {

    public DialogFrag_Problems_EnableTracking() {
        super();
        setParentDialogCall(dialogs::repeatAskEnableTracking);

        // We exclude TRACKING_OFF from the problems because this dialog is shown:
        // - either after tracking was just turned on - then the problem does not exist now
        // - or just after setting future tracking auto-start - then tracking is off but we ignore
        //   the problem, because tracking will be turned on by LocActivator - here we only inform
        //   the user in advance that once LocActivator fires tracking will not work unless the user
        //   fixed the problems shown in this dialog now
        setCheckProblemArrCall(appState::checkForTrackingLater);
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