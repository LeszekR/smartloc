package smartloc.truckphone.info.infoForPhoneUser.controller;

import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;

/**
 * <ul>
 * <li> {@link EShowAskTracking#DIALOG_NEVER} for {@link MainLoop} which should not ask for
 * tracking but should only update tracking-button and notification
 * <br>(<tt>MainLoop</tt> will ask for solving tracking problems anyway
 * with its call to {@link Reminders} who also check tracking problems), </li>
 * <li> {@link EShowAskTracking#DIALOG_ALWAYS} - when triggered by the user trying to do
 * sth that requires tracking which is unavailable now due to the problems. </li>
 * <li> other values depending on whether app is visible and who asks for showing the info. </li>
 * </ul>
 */
public enum EShowAskTracking {
    DIALOG_NEVER,
    DIALOG_ALWAYS,
    DIALOG_IF_HAS_PROBLEMS,
    DIALOG_IF_HAS_PROBLEMS_EXCEPT_TRACKING_OFF,
    DIALOG_IF_TRACKING_ON_BUT_HAS_PROBLEMS;
}
