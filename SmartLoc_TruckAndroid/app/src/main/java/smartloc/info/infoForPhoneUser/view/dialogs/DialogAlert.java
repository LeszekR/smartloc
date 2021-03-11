package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;

import smartloc.main.controller.main.Main;


public class DialogAlert implements DialogInterface.OnClickListener {

    public enum EResult {YES, NO, CANCEL}


    private final AlertDialog.Builder builder;
    private EResult eResult;


    @Inject
    public DialogAlert(@NotNull Main main) {
        builder = new AlertDialog.Builder(main);
    }


    /** UTILITY DIALOGS */
    // =============================================================================================
    public void info(@NotNull String message) {
        show(message, "Ok", null, null, null);
    }

    public boolean okCancel(@NotNull String message) {
        EResult eResult = show(message, "Ok", "Cancel", null, null);
        return eResult == EResult.YES;
    }

    public boolean yesNo(@NotNull String message) {
        EResult eResult = show(message, "Yes", "No", null, null);
        return eResult == EResult.YES;
    }

    @NotNull
    public EResult yesNoCancel(@NotNull String message) {
        return show(message, "Yes", "No", "Cancel", null);
    }

    @NotNull
    public EResult show(
            @NotNull String message,
            @Nullable CharSequence butTextYes,
            @Nullable CharSequence butTextNo,
            @Nullable CharSequence butTextCancel,
            @Nullable View view) {

        if (view == null)
            builder.setMessage(message);
        else {
            builder.setTitle(message);
            builder.setView(view);
        }

        builder.setPositiveButton(butTextYes, this);
        if (butTextNo != null)
            builder.setNeutralButton(butTextNo, this);
        if (butTextCancel != null)
            builder.setNegativeButton(butTextCancel, this);

        eResult = EResult.CANCEL;
        builder.show();
        return eResult;
    }


    /**  CLICK LISTENER */
    // =============================================================================================
    @Override
    public void onClick(DialogInterface dialog, int which) {

        // source for button roles:
        // https://developer.android.com/guide/topics/ui/dialogs#AddingButtons

        switch (which) {
            case DialogInterface.BUTTON_POSITIVE:
                eResult = EResult.YES;
                break;
            case DialogInterface.BUTTON_NEUTRAL:
                eResult = EResult.NO;
                break;
            case DialogInterface.BUTTON_NEGATIVE:
                eResult = EResult.CANCEL;
                break;
        }
    }
}
