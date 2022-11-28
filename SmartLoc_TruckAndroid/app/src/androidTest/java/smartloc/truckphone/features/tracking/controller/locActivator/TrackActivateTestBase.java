package smartloc.truckphone.features.tracking.controller.locActivator;

import smartloc.truckphone.R;
import smartloc.truckphone.main.controller.requirements.EProblem;
import smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestSuperclasses.InstrTestBase_Functional;

class TrackActivateTestBase extends InstrTestBase_Functional {

    protected void clickDialogTrackingStop_StopNow() {
        setDialogStartTracking_delayedTime(1, 2, 3);
        uiWaitClick_textIdContains(R.string.dialog_tracking_stop_button_stop);
    }

    protected void clickButtonTracking_Enable() {
        uiWaitClick_textIdContains(R.string.button_main_tracking_enable);
    }

    protected void clickButtonTracking_Disable() {
        uiWaitClick_textIdContains(R.string.button_main_tracking_disable);
    }

    protected void clickDialogTrackingStart_StartNow() {
        uiWaitClick_textIdContains(R.string.dialog_tracking_start_button_start_now);
    }

    protected void clickDialogTrackingStart_StartLater() {
        setDialogStartTracking_delayedTime(1, 2, 3);
        uiWaitClick_textIdContains(R.string.dialog_tracking_start_button_start_delayed);
    }

    protected void clickDialogTrackingStart_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_tracking_start_button_start_delayed);
    }

    protected void clickDialogTrackingStop_Cancel() {
        setDialogStartTracking_delayedTime(1, 2, 3);
        uiWaitClick_textIdContains(R.string.dialog_tracking_stop_button_dont_stop);
    }

    protected void clickButtonTracking_FixOrDisable() {
        uiWaitClick_textIdContains(R.string.button_main_tracking_disable_or_fix);
    }

    protected void clickDialogTrackingFix_forNowSwitchToGps_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_onNow_butSwitchToGps);
    }

    protected void clickDialogTrackingFix_fromNotifOrServer_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_from_notification_or_server_command);
    }

    protected void clickDialogTrackingFix_forNowSwitchToGps_fixGps() {
        uiWaitAssertVisible(uiByTextId(R.string.dialog_enable_tracking_onNow_butSwitchToGps));
        problemFixerSpy.setUseRealMethods(true);
        //noinspection ConstantConditions
        uiWaitClick_textIdContains(EProblem.GPS_OFF.problemListTxt);
    }

    protected void clickDialogTrackingFix_forNow_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_startNow_butHasOtherProblems);
    }

    protected void clickDialogTrackingFix_forNow_FixedOk() {
        uiWaitClickButtonOk(R.string.dialog_enable_tracking_now_fixed);
    }

    protected void clickDialogTrackingFix_forLater_FixedOk() {
        uiWaitClickButtonOk(R.string.dialog_enable_tracking_later_fixed);
    }

    protected void clickDialogTrackingFix_forNow_fixGps() {
        uiWaitAssertVisible(uiByTextId(R.string.dialog_enable_tracking_startNow_butHasOtherProblems));
        problemFixerSpy.setUseRealMethods(true);
        //noinspection ConstantConditions
        uiWaitClick_textIdContains(EProblem.GPS_OFF.problemListTxt);
    }

    protected void clickDialogTrackingFix_forLater_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_enableLater);
    }

    protected void clickDialogTrackingFix_forLater_FixGps() {
        uiWaitAssertVisible(uiByTextId(R.string.dialog_enable_tracking_enableLater));
        problemFixerSpy.setUseRealMethods(true);
        //noinspection ConstantConditions
        uiWaitClick_textIdContains(EProblem.GPS_OFF.problemListTxt);
    }

    protected void clickDialogTrackingFix_fromNotification_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_enable_tracking_from_notification_or_server_command);
    }

    protected void showDialogReminders() {
        dialogsSpy.askReminders();
    }

    protected void clickDialogReminders_Ok() {
        uiWaitClickButtonOk(R.string.dialog_reminders_ok);
    }

    protected void clickDialogReminders_Cancel() {
        uiWaitClickButtonCancel(R.string.dialog_reminders_with_problems);
    }

    protected void clickDialogReminders_FixTrackingOff() {
        problemFixerSpy.setUseRealMethods(true);
        uiWaitClick_textIdContains(EProblem.TRACKING_OFF.problemListTxt);
    }

    protected void clickDialogReminders_FixGpsOff() {
        problemFixerSpy.setUseRealMethods(true);
        uiWaitClick_textIdContains(EProblem.GPS_OFF.problemListTxt);
    }
}
