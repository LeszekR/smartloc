package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;

import org.jetbrains.annotations.NotNull;

import lombok.Getter;
import smartloc.truckphone.R;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.main.controller.requirements.AuthenticationChecker;
import smartloc.truckphone.utils.debugTools.DebugSettings;
import smartloc.truckphone.utils.debugTools.MyLog;

import static smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

/**
 * This dialog serves as progress-bar for {@link AuthenticationChecker}.
 * Should only show while <tt>AutenticationChecker</tt> is working (trying to get Firebase and/or Password).
 * <br><br>
 * {@link DialogFragBase#showDialog()} will not show it in case the app is not showing at the moment.
 * <br><br>
 * {@link AuthenticationChecker} is only triggered by {@link MainLoop} which runs in background
 * thread.
 * <br>Hence scenario is possible under which at the moment <tt>AuthenticationChecker</tt> starts
 * its job the app is not visible, but is opened while the job is under way. In such a case
 * <tt>DialogFrag_ProgressAuth</tt> should be shown immediately.
 * <br><br>
 */
public class DialogFrag_ProgressAuth extends DialogFragBase {

    @Getter private ImageView iconFirebase;
    @Getter private ProgressBar progressFirebase;
    @Getter private ImageView iconPassword;
    @Getter private ProgressBar progressPassword;

    @Override
    public boolean dropWaitingBrothers() {
        return false;
    }

    @Override
    public String brothersId() {
        return brothersId_ProgressAuth();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_ProgressAuth() {
        return makeBrothersId(DialogFrag_ProgressAuth.class);
    }

    @Override
    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_auth_progres,
                getString(R.string.dialog_info_auth_in_progres))
                .buttonYes(addButton(
                        getString(R.string.button_auth_close_window_smartloc_continues),
                        null))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // TODO control icons and progress-bars from outside in line with actual progress of authentication process
        //  => ? bind both widgets - Firebase and Password - with LiveData controlled by AuthenticationChecker
        //  or by appState.hasPassword() and appState.hasFirebase()

        iconFirebase = ((ImageView) view.findViewById(R.id.auth_firebase_icon));
        progressFirebase = ((ProgressBar) view.findViewById(R.id.auth_firebase_progressbar));

        iconPassword = ((ImageView) view.findViewById(R.id.auth_password_icon));
        progressPassword = ((ProgressBar) view.findViewById(R.id.auth_password_progressbar));

//        if (appState.hasFirebase())
//            //     … show FirebaseView: hasFireb ?  GREEN : RED;
//            if (appState.hasPassword())
        //     … show PasswordView: hasPass ?  GREEN : RED;


        //     if hasFireb & hasPass
        //         say "Smartloc has successfully connected to the server.";
        //     … show FirebaseView GREEN;
        //     … show PasswordView GREEN;
        //     button: Ok;
        //     else
        //         say "Smartloc is establishing connection with the server...\n\nYou may close this window - SmartLoc will continue. You can always check status of server connection by tapping server icon in top-right corner of the app.";
        //     … show FirebaseView: hasFireb ?  GREEN : RED;
        //     … show PasswordView: hasPass ?  GREEN : RED;
        //     … show "waiting" gif with moving circle etc;
        //     button: Exit app;
        // BUT_Ok_dlgInfoAuthStatus () {
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgInfoAuthStatus () {
        //     MAIN.exitNoAsk;
        //     THIS.dismissDialog;
    }

    @Override
    public void showDialog() {
//        // TODO remove DEBUG_SETTINGS from here after tests
//        if (appState.isAuthCheckerWorking() || DebugSettings.DEBUG_SESSION)
//            super.showDialog();
//        else
//            dialogs.showNextDialog();

//        if (!appState.isAuthCheckerWorking() && !DebugSettings.DEBUG_SESSION)
//            dialogs.showNextDialog();
//        else
            super.showDialog();
    }

    @Override
//    public void onStart() {
//        super.onStart();
    public void onAttach(@NotNull Context context) {
        MyLog.d(TAG, "onAttach()");
        super.onAttach(context);

        // this will call onDetach() where Dialogs.showNextDialog() is called
        if (!appState.isAuthCheckerWorking() && !DebugSettings.DEBUG_SESSION)
            dismiss();
    }
}