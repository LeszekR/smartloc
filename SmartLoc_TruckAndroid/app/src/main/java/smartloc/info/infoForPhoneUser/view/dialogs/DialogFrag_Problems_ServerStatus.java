package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import lombok.Setter;
import smartloc.globals.utils.UtilsTime;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;
import smartloc.utils.debugTools.DebugSettings;

public class DialogFrag_Problems_ServerStatus extends DialogFrag_Problems {

    @Setter private ReqsStorage reqsStorage;
    @Setter private UtilsTime utilsTime;
//    private final ReqsStorage reqsStorage;
//    private final UtilsTime utilsTime;

    public DialogFrag_Problems_ServerStatus() {
        super();
        reqsStorage = main.appGraph.reqsStorage();
        utilsTime = main.appGraph.utilsTime();
    }
//    public DialogFrag_Problems_ServerStatus() {
//        super();
//        problemFixer, problems, reqsStorage, utilsTime
//        this.parentDialogCall = parentDialogCall;
//        this.checkProblemArrCall = checkProblemArrCall;
//        this.messageFixProblemsId = messageFixProblemsId;
//        this.messageAllFixedId = messageAllFixedId;
//        this.problems = problems;
//    }


//    public DialogFrag_Problems_ServerStatus(@NotNull Main main,
//                                            @NotNull AppState appState,
//                                            @NotNull Dialogs dialogs,
//                                            @NotNull ProblemFixer problemFixer,
//                                            @Nullable ProblemArr problems,
//                                            @NotNull ReqsStorage reqsStorage,
//                                            @NotNull UtilsTime utilsTime) {
//        super(main,
//                appState,
//                dialogs,
//                problemFixer,
//                dialogs::repeatInfoServerStatus,
//                appState::checkForServer,
//                R.string.dialog_problems_server_out,
//                R.string.dialog_problems_server_ok,
//                problems);
//
//        this.reqsStorage = reqsStorage;
//        this.utilsTime = utilsTime;
//    }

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

            // TODO remove this after tests
            if (DebugSettings.SERVER_LONG_OUT > 0) timeServerLost = DebugSettings.SERVER_LONG_OUT;

            String timeElapsed = utilsTime.stringRoundDaysHrsMinutes(timeServerLost);
            String msg = getString(R.string.dialog_problems_server_out_long);
            msg = msg.replace("~", timeElapsed);
            setMessage(view, msg);
        }
    }
}