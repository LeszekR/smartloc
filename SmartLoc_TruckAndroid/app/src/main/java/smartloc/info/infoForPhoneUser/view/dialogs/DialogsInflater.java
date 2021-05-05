package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;

import androidx.annotation.NonNull;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.main.controller.main.AppState;
import smartloc.truckPhone.R;
import smartloc.utils.debugTools.MyLog;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFragBase.CONNECTOR;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFragBase.makeBrothersName;

public class DialogsInflater {


    private final String TAG = getClass().getSimpleName();

    private final Dialogs dialogs;
    private final AppState appState;

    private String dialogClass;
    private Integer messageFixProblemsId;
    private Integer messageAllFixedId;


    public DialogsInflater(
            @NonNull Dialogs dialogs,
            @NonNull AppState appState) {
        this.dialogs = dialogs;
        this.appState = appState;
    }

    public void setDialogId(@NotNull String dialogId) {
        String[] dialogIdArr = dialogId.split(CONNECTOR);
        dialogClass = dialogIdArr[0];
        messageFixProblemsId = dialogIdArr.length == 2 ? Integer.parseInt(dialogIdArr[1]) : 0;
        messageAllFixedId = dialogIdArr.length == 3 ? Integer.parseInt(dialogIdArr[2]) : 0;
    }

    public void inject(@NotNull DialogFragBase dialog) {

        if (dialogClass.equals(DialogFrag_InfoMessage.class.getName()))
            ((DialogFrag_InfoMessage) dialog).setMessageId(messageFixProblemsId);

        else if (dialogClass.equals(DialogFrag_Problem_SingleFix.class.getName()))
            ((DialogFrag_Problem_SingleFix) dialog).setProblem(EProblem.values()[messageFixProblemsId]);

        else if (dialogClass.equals(DialogFrag_Problems_EnableTracking.class.getName())) {
            DialogFrag_Problems_EnableTracking dialogP = (DialogFrag_Problems_EnableTracking) dialog;
            dialogP.setMessageFixProblemsId(messageFixProblemsId);
            dialogP.setMessageAllFixedId(messageAllFixedId);
            dialogP.setParentDialogCall(dialogs::repeatAskEnableTracking);
            dialogP.setCheckProblemArrCall(appState::checkForTracking);

        } else if (dialogClass.equals(DialogFrag_Problems.class.getName())) {
            DialogFrag_Problems dialogP = (DialogFrag_Problems) dialog;
            dialogP.setMessageFixProblemsId(messageFixProblemsId);
            dialogP.setMessageAllFixedId(messageAllFixedId);

            if (messageFixProblemsId == R.string.dialog_reminders) {
                dialogP.setParentDialogCall(dialogs::repeatReminders);
                dialogP.setCheckProblemArrCall(appState::checkRequirementsBase);

            } else if (messageFixProblemsId == R.string.dialog_problems_network){
                dialogP.setParentDialogCall(dialogs::repeatAskEnableNetwork);
                dialogP.setCheckProblemArrCall(appState::checkForNetwork);

            } else if (messageFixProblemsId == R.string.dialog_problems_camera){
                dialogP.setParentDialogCall(dialogs::repeatAskEnableCamera);
                dialogP.setCheckProblemArrCall(appState::checkForCamera);

            } else if (messageFixProblemsId == R.string.dialog_problems_files){
                dialogP.setParentDialogCall(dialogs::repeatAskEnableGallery);
                dialogP.setCheckProblemArrCall(appState::checkForFiles);

            } else if (messageFixProblemsId == R.string.dialog_problems_auth){
                dialogP.setParentDialogCall(dialogs::repeatAskEnableAuth);
                dialogP.setCheckProblemArrCall(appState::checkForAuth);
            }
        }
        else
            MyLog.d(TAG, "Dialog non-injectable: " + dialogClass);
//            throw MException.get(EProdException.DIALOG_UNKNOWN, dialogClass);
    }

    public DialogFragBase create() {
        try {
            return (DialogFragBase) Class.forName(dialogClass).getConstructor().newInstance();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
//        return Class.forName(dialogClass).getConstructor();
//
//        boolean err = false;
//        DialogFragBase dialogFrag = null;
//
//        // ...........................................................
//        if (dialogClass.equals(DialogFrag_AskDoExit.class.getSimpleName()))
//            dialogFrag = new DialogFrag_AskDoExit();
//
//            // ...........................................................
//        else if (isType(DialogFrag_InfoMessage.class, R.string.dialog_info_cant_copy_unread_order))
//            if (actionType == ActionType.CREATE)
//                return new DialogFrag_InfoMessage();
//            else
//                ((DialogFrag_InfoMessage) dialog).setMessageId(R.string.dialog_info_cant_copy_unread_order);
//
//            // ...........................................................
//        else if (isType(DialogFrag_InfoMessage.class, R.string.dialog_info_zero_curr_orders))
//            if (actionType == ActionType.CREATE)
//                return new DialogFrag_InfoMessage();
//            else
//                ((DialogFrag_InfoMessage) dialog).setMessageId(R.string.dialog_info_zero_curr_orders);
//
//            // ...........................................................
//        else
//            throw MException.get(EProdException.DIALOG_UNKNOWN, dialogId);
//
//        return dialogFrag;
    }

    private boolean isType(@NotNull Class<?> mClass, @Nullable Integer stringId) {
        return makeBrothersName(mClass, stringId)
                .equals(makeBrothersName(dialogClass, messageFixProblemsId, null));
    }
}
