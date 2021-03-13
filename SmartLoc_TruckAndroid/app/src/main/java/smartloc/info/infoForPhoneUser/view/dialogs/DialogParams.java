package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.DialogInterface;
import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Builder;

@Builder
class DialogParams {

    @NotNull public final String message;
    @NotNull public final ButtonParams buttonYes;
//    @Builder.Default public final ButtonParams buttonYes = new ButtonParams("Ok", null);
    @Builder.Default public final ButtonParams buttonNo = null;
    @Builder.Default public final ButtonParams buttonCancel = null;
    @Builder.Default public final View view = null;
    @Builder.Default public final boolean cancelable = false;

    public static DialogParamsBuilder builder(@NotNull String message){
        return new DialogParamsBuilder().message(message);
    }

    public static ButtonParams addButtonParams(@NotNull String caption, @Nullable DialogInterface.OnClickListener listener) {
        return new ButtonParams(caption, listener);
    }

    public static final class ButtonParams {
        @NotNull public final String caption;
        @Nullable public final DialogInterface.OnClickListener listener;

        public ButtonParams(@NotNull String caption, @Nullable DialogInterface.OnClickListener listener) {
            this.caption = caption;
            this.listener = listener;
        }
    }
}
