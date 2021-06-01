package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import lombok.Setter;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.R;
import smartloc.truckphone.utils.debugTools.DebugSettings;

public class DialogFrag_Problems_ServerStatus extends DialogFrag_Problems {

    @Setter private ReqsStorage reqsStorage;
    @Setter private UtilsTime utilsTime;

    public DialogFrag_Problems_ServerStatus() {
        super();
        reqsStorage = main.appGraph.reqsStorage();
        utilsTime = main.appGraph.utilsTime();
        this.messageFixProblemsId = R.string.dialog_problems_server_out;
        this.messageAllFixedId = R.string.dialog_problems_server_ok;
        setParentDialogCall(dialogs::repeatInfoServerStatus);
        setCheckProblemArrCall(appState::checkForServer);
    }

    @Override
    public String brothersId() {
        return brothersId_ServerStatus();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_ServerStatus() {
        return makeBrothersId(DialogFrag_Problems_ServerStatus.class);
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        super.prepViewCustom(view, savedInstanceState);
        if (appState.isServerLongOut() || DebugSettings.SERVER_LONG_OUT > 0) {
            Long timeServerLost = reqsStorage.getTimeServerLost();

            // TODO 9: remove this after tests
            if (DebugSettings.SERVER_LONG_OUT > 0) timeServerLost = DebugSettings.SERVER_LONG_OUT;

            String timeElapsed = utilsTime.stringRoundDaysHrsMinutes(timeServerLost);
            String msg = getString(R.string.dialog_problems_server_out_long);
            msg = msg.replace("~", timeElapsed);
            setMessage(view, msg);
        }
    }
}