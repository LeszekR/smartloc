package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import smartloc.globals.components.problemList.ProblemArr;
import smartloc.globals.utils.UtilsTime;
import smartloc.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;
import smartloc.utils.debugTools.DebugSettings;

public class a_DialogFrag_Problems_ServerStatus extends a_DialogFrag_Problems_AskFix {

    private final ReqsStorage reqsStorage;
    private final UtilsTime utilsTime;

    public a_DialogFrag_Problems_ServerStatus(@NotNull Main main,
                                              @NotNull AppState appState,
                                              @NotNull Dialogs dialogs,
                                              @NotNull ProblemFixer problemFixer,
                                              @Nullable ProblemArr problems,
                                              @NotNull ReqsStorage reqsStorage,
                                              @Nullable UtilsTime utilsTime) {

        super(main,
                appState,
                dialogs,
                problemFixer,
                dialogs::repeatInfoServerStatus,
                appState::checkForServer,
                R.string.dialog_problems_server_out,
                R.string.dialog_problems_server_ok,
                problems);

        this.reqsStorage = reqsStorage;
        this.utilsTime = utilsTime;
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