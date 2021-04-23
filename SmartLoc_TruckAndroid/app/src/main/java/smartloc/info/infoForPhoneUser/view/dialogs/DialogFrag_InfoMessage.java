package smartloc.info.infoForPhoneUser.view.dialogs;

import android.os.Bundle;
import android.view.View;

import org.jetbrains.annotations.NotNull;

import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_InfoMessage extends DialogFragBase {

    private final int messageId;

    public DialogFrag_InfoMessage(@NotNull Main main,
                                  @NotNull AppState appState,
                                  @NotNull Dialogs dialogs,
                                  int messageId) {

        super(main, appState, dialogs);
        this.messageId = messageId;
    }

    /**
     * Always returns <tt>true</tt> because other <tt>DialogFrag_InfoMessages</tt> in
     * {@link Dialogs#dialogQueue} usually will carry different messages to this one.
     * <br><br>In case any of them happens to carry the same message as this one it will show it -
     * preventing that does not seem worth coding effort since it is expected to be extremely rare.
     * If it happens otherwise - refactor this.
     */
    @Override
    public boolean dropWaitingBrothers() {
        return true;
    }

    @Override
    public String brothersName() {
        return super.brothersName() + "-" + messageId;
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        return DialogParams.builder(
                R.layout.dialog_info,
                getString(messageId))
                .buttonYes(addButton(getString(R.string.dialog_button_ok), null))
                .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {
        // does not need any special setting
    }
}