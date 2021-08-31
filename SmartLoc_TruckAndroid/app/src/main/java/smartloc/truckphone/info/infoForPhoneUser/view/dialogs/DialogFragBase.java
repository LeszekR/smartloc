package smartloc.truckphone.info.infoForPhoneUser.view.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import smartloc.truckphone.R;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.Main;

abstract class DialogFragBase extends DialogFragment {

    protected final String TAG = getClass().getSimpleName();

    public static final String CONNECTOR = "~";

    @NotNull
    abstract protected DialogParams makeDialogParams();

    /**
     * This method should only be called in {@link Dialogs#showNextDialog()} what happens AFTER this
     * dialog is closed.
     * <br>By that time this dialog will have checked the state of its problems and its
     * <tt>problems</tt> array will either be set to <tt>null</tt> or <tt>non-null</tt>.
     * <br><br>
     * It tells {@link Dialogs#showNextDialog()} whether to remove other dialogs of this implementation
     * class-type from <tt>Dialogs.dialogQueue</tt> that may have been put there waiting for showing
     * and not show them at all.
     * <br><br>
     * (Method made <tt>abstract</tt> to force the developer to implement it and this way to learn
     * the use of it. It could be just overloaded but then during the app lifetime some devs might not
     * find out its existence and try and create unnecessary alternative solutions.)
     * <br><br>
     * EXAMPLE USES:
     * <ul>
     *     <li>In dialogs asking for fixing problems when such implementation of <tt>DialogFragBase</tt>
     *     has just been shown and now it calls {@link Dialogs#showNextDialog()}, and ALL problems
     *     it asked for fixing are fixed now - <tt>dropWaitingBrothers</tt> should return <tt>true</tt>
     *     because they would only confirm that the problem/problems is/are fixed, so showing them
     *     time and again makes no sense now.</li>
     *
     *     <li>In dialogs asking for fixing problems when such implementation of <tt>DialogFragBase</tt>
     *     has just been shown and now it calls {@link Dialogs#showNextDialog()}, and NOT ALL
     *     problems it asked for fixing are fixed now - <tt>dropWaitingBrothers</tt> should return
     *     <tt>false</tt> because the user should be asked again to fix the problem/problems, so
     *     the brother-dialogs should actually be shown.</li>
     *
     *     <li>Should return <tt>false</tt> for {@link DialogFrag_InfoMessage} on assumption that
     *     various messages may be waiting for the user to see, and they should see them all,
     *     regardless of the fact that they all represent the same <tt>DialogFragBase</tt>
     *     implementation.</li>
     * </ul>
     */
    abstract public boolean dropWaitingBrothers();

    /**
     * Allows customising the view defined in {@link DialogParams#layoutId}: setting listeners,
     * button texts and all. By default <tt>DialogFragBase</tt> only takes care of 3 standard buttons:
     * positive, negative and neutral (cancel). If any other widgets are defined in the layout -
     * here is the place where you must set at least their listeners (unless they have already been
     * set in xml).
     * <br><br>
     * If no custom <tt>layout</tt> is used in the implementation or the <tt>layout</tt> needs
     * no such tweaking - implement the method but leave it empty.
     * <br><br>
     * This method might be declared <tt>non-abstract</tt> but it is made <tt>abstract</tt> on purpose
     * - to force developers to implement it (even empty) and this way force them to learn that
     * path to preparing their custom views for their dialogs has already been built for them to use.
     * <br>
     *
     * @param view               Do NOT pass any {@link View} here - this <tt>View</tt> will be created automatically,
     *                           with buttons set according to <tt>DialogParams</tt> (...in <tt>makeDialogParams()</tt>
     *                           that you must implement...) and passed here automatically in <tt>onCreateView()</tt>.
     * @param savedInstanceState do NOT ass anything here - {@link Bundle} provided by OS will be
     *                           passed here automatically
     */
    abstract protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState);

    protected final Main main;
    protected final AppState appState;
    protected final Dialogs dialogs;

    protected Button buttonYes;


    public DialogFragBase() {
        this.main = Main.getMainContext();
        this.dialogs = main.appGraph.dialogs();
        this.appState = main.appGraph.appState();
        dialogs.setDialogShowingNow(this);
    }

    /**
     * Used in {@link Dialogs#showNextDialog()} to identify brothers of this implementation that
     * should be removed from {@link Dialogs#dialogQueue} if <tt>dropWaitingBrothers()</tt>
     * returns <tt>true</tt>.
     *
     * @return <tt>String</tt> unique to this dialog  allowing to identify and remove all dialogs
     * asking to fix the same problem - <tt>SimpleClassName</tt> will suffice when
     * there is just one such dialog class, but concatenated with sth unique for classes
     * that can carry various dialogs (e.g.: {@link EProblem#name()} for
     * {@link DialogFrag_Problem_SingleFix} objects).
     */
    public abstract String brothersId();

    /**
     * @param messageId1 Some implementations are specialised dialogs and can be uniquely identified
     *                   by their class name, while having fixed message - hence both message ids
     *                   can be <tt>null</tt> for those implementations.
     * @param messageId2
     * @return unique id of the dialog to be used in {@link Dialogs#dialogQueue}
     */
    protected static String makeBrothersId(@NotNull String className, @Nullable Integer messageId1, @Nullable Integer messageId2) {
        return className
                + (messageId1 == null ? "" : CONNECTOR + messageId1)
                + (messageId2 == null ? "" : CONNECTOR + messageId2);
    }

    protected static String makeBrothersId(@NotNull Class<?> mClass, @Nullable Integer messageId) {
        return makeBrothersId(mClass.getName(), messageId, null);
    }

    protected static String makeBrothersId(@NotNull Class<?> mClass, @NotNull EProblem problem) {
        return mClass.getName() + CONNECTOR + problem.ordinal() + CONNECTOR + problem.name();
    }

    protected static String makeBrothersId(@NotNull Class<?> mClass) {
        return makeBrothersId(mClass.getName(), null, null);
    }

    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);

        DialogParams dialogParams = makeDialogParams();

        View view = LayoutInflater.from(requireContext()).inflate(dialogParams.layoutId, null);
        prepViewButtons(view, dialogParams);
        prepViewCustom(view, savedInstanceState);
        setCancelable(dialogParams.cancelable);

        return new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();
    }

    @Override
    public void onAttach(@NotNull Context context) {
        super.onAttach(context);
        dialogs.setDialogShowingNow(this);
    }

    @Override
    public void onDetach() {
        super.onDetach();

        // If app was killed by OS and some dialog was on top at that moment, and now the app
        // is being restored from recent-apps, and the dialog will not show (e.g. it is
        // DialogFrag_Problems with messageAllFixedId=null, or DialogFrag_ProgressAuth while
        // auth is already done) => then the dialog instead of showing will call
        // Dialogs.showNextDialog() => but at this moment the app is not visible, what will
        // result in NOT SHOWING the next dialog if we poll it from dialogQueue and
        // call its DialogFragBase.showDialog()
        if (appState.isAppVisible())
            dialogs.showNextDialog();
        else {
            dialogs.dropDialog(brothersId());
            dialogs.saveCurrentDialog(null, null);
        }
    }

    private void prepViewButtons(@NotNull View view, @NotNull DialogParams dialogParams) {

        if (dialogParams.buttonYes == null)
            throw MException.get(EProdException.DIALOG_BUTTON_YES_NOT_DEFINED, TAG);

        setMessage(view, dialogParams.message);

        buttonYes = view.findViewById(R.id.dialog_button_yes);
        buttonYes.setText(dialogParams.buttonYes.caption);
        setMyOnClickListener(buttonYes, dialogParams.buttonYes.listener);

        Button button;

        if (dialogParams.buttonNo != null) {
            button = inflateButton(view, R.id.dialog_button_no);
            button.setText(dialogParams.buttonNo.caption);
            setMyOnClickListener(button, dialogParams.buttonNo.listener);
        }

        if (dialogParams.buttonCancel != null) {
            button = inflateButton(view, R.id.dialog_button_cancel);
            button.setText(dialogParams.buttonCancel.caption);
            setMyOnClickListener(button, dialogParams.buttonCancel.listener);
        }
    }

    protected void setMessage(@NotNull View view, @NotNull String message) {
        ((TextView) view.findViewById(R.id.dialog_text_message))
                .setText(message);
    }

    protected void setMyOnClickListener(@NotNull Button button, @Nullable View.OnClickListener listener) {
        button.setOnClickListener(v -> {
            if (listener != null)
                listener.onClick(v);
            dismiss();
        });
    }

    private Button inflateButton(@NotNull View view, int p) {
        final View viewFound = view.findViewById(p);
        return (Button) (viewFound instanceof Button ? viewFound : ((ViewStub) viewFound).inflate());
    }

    /**
     * This method checks if the app is visible. If it is not - e.g. due to the user moving to
     * Settings to come back afterwards- then it:
     * <ul>
     *      <li>will not show the dialog,</li>
     *      <li>and by being called in each <tt>DialogFragBase</tt> waiting in {@link Dialogs#dialogQueue}
     *      will remove all waiting dialogs from the <tt>dialogQueue</tt> and none of them will show,
     *      even when the user comes back to the app - e.g. from Settings =>
     *      make sure this is the desired behaviour.</li>
     * </ul>
     */
    public void showDialog() {
        if (!appState.isAppVisible())
            return;

        super.show(
                appState.getCurrActivity().getSupportFragmentManager(),
                this.getClass().getSimpleName());
    }

    /**
     * We want default <tt>show()</tt> to call our own <tt>showDialog()</tt> since in many
     * implementations <tt>showDialog()</tt> does specific extra work before showing the dialog.
     * <br><br>
     * This override is necessary for OS to show dialog when the app is coming back from background
     * after it was killed. OS needs no args constructor then (that is why the constructor must
     * inject all objects from outside - not accept dependencies as args) plus <tt>show()</tt>
     * accessible to OS.
     * <br>We ignore inherited args since we get them in our <tt>showDialog()</tt> method.
     */
    @Override
    public void show(@NonNull androidx.fragment.app.FragmentManager manager, @Nullable String tag) {
        this.showDialog();
    }

    @Nullable
    protected String stringRes(@Nullable Integer stringId) {
        if (stringId == null)
            return null;
        return main.getString(stringId);
    }

//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        MyLog.d(TAG, "3 ==> DialogFrag_Problems.onCreate()");
//        super.onCreate(savedInstanceState);
//    }
//
//    @NotNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        MyLog.d(TAG, "==> onCreateDialog()");
//        return super.onCreateDialog(savedInstanceState);
//    }
//
//    @Override
//    public View onCreateView(@NotNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
//        MyLog.d(TAG, "==> onCreateView()");
//        return super.onCreateView(inflater, container, savedInstanceState);
//    }
//
//    @Override
//    public void onActivityCreated(Bundle savedInstanceState) {
//        MyLog.d(TAG, "==> onActivityCreated()");
//        super.onActivityCreated(savedInstanceState);
//    }
//
//    @Override
//    public void onViewCreated(View view, Bundle savedInstanceState){
//        MyLog.d(TAG, "==> onViewCreated()");  // never called
//        super.onViewCreated(view, savedInstanceState);
//    }
//
//    @Override
//    public void onViewStateRestored(Bundle savedInstanceState) {
//        final int n = problems == null ? 0 : problems.size();
//        MyLog.d(TAG, "==> onViewStateRestored(), problems size: " + n + ", messageAllFixedId: " + messageAllFixedId);
//
//        super.onViewStateRestored(savedInstanceState);
//    }
//
//    @Override
//    public void onResume() {
//        MyLog.d(TAG, "==> onResume()");
//        super.onResume();
//    }
//
//    // ...........................................................
//    @Override
//    public void onPause() {
//        MyLog.d(TAG, "==> onPause()");
//        super.onPause();
//    }
//
//    @Override
//    public void onStop() {
//        MyLog.d(TAG, "==> onStop()");
//        super.onStop();
//    }
//
//    @Override
//    public void onSaveInstanceState(@NonNull android.os.Bundle outState) {
//        MyLog.d(TAG, "==> onSaveInstanceState()");
//        super.onSaveInstanceState(outState);
//    }
//
//    @Override
//    public void onDestroyView() {
//        MyLog.d(TAG, "==> onDestroyView()");
//        super.onDestroyView();
//    }
//
//    @Override
//    public void onDestroy() {
//        MyLog.d(TAG, "==> onDestroy()");
//        super.onDestroy();
//    }
}