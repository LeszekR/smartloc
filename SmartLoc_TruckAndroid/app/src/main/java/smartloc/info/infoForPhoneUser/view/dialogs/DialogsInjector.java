package smartloc.info.infoForPhoneUser.view.dialogs;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.main.controller.main.AppState;
import smartloc.truckPhone.R;

import static smartloc.globals.utils.UtilStatic.isStringNumeric;
import static smartloc.info.infoForPhoneUser.view.dialogs.DialogFragBase.CONNECTOR;

/**
 * Class serving dialogs that need some fields to be injected dynamically.
 * <br><br>
 * This solution is necessary for Android OS to show dialog when the app is coming back from background
 * after it was killed. OS needs no args constructor then.
 * <br><br>Since we must create each dialog with no-args constructor we must not pass the dialog's
 * dependencies as args in its constructor - but then it must have a way of getting them by itself.
 * <tt>DialogsInjector</tt> is the place where the dialog gets its specific messages and callbacks.
 * <br><br>
 * This requires two pieces of code from the dev for any new dynamically-set dialog:
 * <ul>
 *     <li> Injection for the dialog  must be added here in {@link DialogsInjector#inject(DialogFragBase)}
 *          as another "if" case. It must fill the dialog's dynamically changing fields
 *          (and only those - fixed ones should be filled in the dialog's constructor). </li>
 *     <li> The dialog itself must call {@link DialogsInjector#inject(DialogFragBase)} in its
 *          constructor passing itself there.</li>
 * </ul>
 * EXAMPLES:
 * <ul>
 *     <li>{@link DialogFrag_InfoMessage}</li>
 *     <li>{@link DialogFrag_Problem_SingleFix}</li>
 *     <li>{@link DialogFrag_Problems}</li>
 *     <li>{@link DialogFrag_Problems_EnableTracking}</li>
 * </ul>
 */
public class DialogsInjector {


    private final String TAG = getClass().getSimpleName();

    @Setter private Dialogs dialogs;
//    private final Dialogs dialogs;
    private final AppState appState;

    private String dialogClass;
    private Integer messageFixProblemsId;
    private Integer messageAllFixedId;


    @Inject
    public DialogsInjector(
           /* @NonNull Dialogs dialogs,
           */ @NonNull AppState appState) {
//        this.dialogs = dialogs;
        this.appState = appState;
    }

    public void setDialogId(@NotNull String dialogId) {
        String[] dialogIdArr = dialogId.split(CONNECTOR);

        dialogClass = dialogIdArr[0];
        messageFixProblemsId = dialogIdArr.length > 1 ? Integer.parseInt(dialogIdArr[1]) : null;

        // 3-rd part may be not numeric when it holds EProblem.name()
        messageAllFixedId =
                dialogIdArr.length > 2 && isStringNumeric(dialogIdArr[2]) ?
                        Integer.parseInt(dialogIdArr[2]) : null;
    }

    /**
     * This method MUST be called in constructor of every {@link DialogFragBase} implementation
     * whose fields must be dynamically set.
     * <br><br>
     *
     * @param dialog
     */
    public void inject(@NotNull DialogFragBase dialog) {

        // INFO MESSAGE
        if (dialogClass.equals(DialogFrag_InfoMessage.class.getName())) {
            ((DialogFrag_InfoMessage) dialog).setMessageId(messageFixProblemsId);
        }

        // PROBLEM SINGLE-FIX
        else if (dialogClass.equals(DialogFrag_Problem_SingleFix.class.getName())) {
            ((DialogFrag_Problem_SingleFix) dialog).setProblem(EProblem.values()[messageFixProblemsId]);
        }

        // PROBLEM MULTI-FIX
        else if (dialogClass.equals(DialogFrag_Problems.class.getName())) {
            DialogFrag_Problems dialogP = (DialogFrag_Problems) dialog;
            dialogP.setMessageFixProblemsId(messageFixProblemsId);
            dialogP.setMessageAllFixedId(messageAllFixedId);

            if (messageFixProblemsId == R.string.dialog_reminders) {
                dialogP.setParentDialogCall(dialogs::repeatReminders);
                dialogP.setCheckProblemArrCall(appState::checkRequirementsBase);

            } else if (messageFixProblemsId == R.string.dialog_problems_network) {
                dialogP.setParentDialogCall(dialogs::repeatAskEnableNetwork);
                dialogP.setCheckProblemArrCall(appState::checkForNetwork);

            } else if (messageFixProblemsId == R.string.dialog_problems_camera) {
                dialogP.setParentDialogCall(dialogs::repeatAskEnableCamera);
                dialogP.setCheckProblemArrCall(appState::checkForCamera);

            } else if (messageFixProblemsId == R.string.dialog_problems_files) {
                dialogP.setParentDialogCall(dialogs::repeatAskEnableGallery);
                dialogP.setCheckProblemArrCall(appState::checkForFiles);

            } else if (messageFixProblemsId == R.string.dialog_problems_auth) {
                dialogP.setParentDialogCall(dialogs::repeatAskEnableAuth);
                dialogP.setCheckProblemArrCall(appState::checkForAuth);
            }
        }

        // SPECIALISED CLASSES that still need dynamic setting of some fields
        else if (dialogClass.equals(DialogFrag_Problems_EnableTracking.class.getName())) {
            ((DialogFrag_Problems_EnableTracking) dialog).setMessageFixProblemsId(messageFixProblemsId);
            ((DialogFrag_Problems_EnableTracking) dialog).setMessageAllFixedId(messageAllFixedId);


        } else
            throw MException.get(EProdException.DIALOG_UNKNOWN, dialogClass);
    }

    public DialogFragBase create() {
        try {
            return (DialogFragBase) Class.forName(dialogClass).getConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
        throw MException.get(EProdException.DIALOG_UNKNOWN, dialogClass, TAG);
    }
}
