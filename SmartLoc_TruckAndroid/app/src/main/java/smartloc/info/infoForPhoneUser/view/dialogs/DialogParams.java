package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.Builder;

@Builder
class DialogParams {

    public final int layoutId;
    @NotNull public final String message;
    @NotNull public final ButtonParams buttonYes;
    @Builder.Default public final ButtonParams buttonNo = null;
    @Builder.Default public final ButtonParams buttonCancel = null;
    @Builder.Default public final boolean cancelable = false;
//    @Builder.Default public final View view = null;

    public static DialogParamsBuilder builder(int layoutId, @NotNull String message){
        return new DialogParamsBuilder().message(message).layoutId(layoutId);
    }

    public static ButtonParams addButtonParams(@NotNull String caption, @Nullable View.OnClickListener listener) {
        return new ButtonParams(caption, listener);
    }

    public static final class ButtonParams {
        @NotNull public final String caption;
        @Nullable public final View.OnClickListener listener;

        public ButtonParams(@NotNull String caption, @Nullable View.OnClickListener listener) {
            this.caption = caption;
            this.listener = listener;
        }
    }
}
