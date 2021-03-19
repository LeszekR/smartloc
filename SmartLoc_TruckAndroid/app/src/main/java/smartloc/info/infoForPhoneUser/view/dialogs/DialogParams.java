package smartloc.info.infoForPhoneUser.view.dialogs;

import android.view.View;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
class DialogParams {

    public final int layoutId;
    @NotNull public final String message;
    @NotNull public final ButtonParams buttonYes;
    @Builder.Default public ButtonParams buttonNo = null;
    @Builder.Default public ButtonParams buttonCancel = null;
    @Builder.Default public boolean cancelable = false;


    public static DialogParamsBuilder builder(int layoutId,
                                              @NotNull String message) {
//    public static DialogParamsBuilder builder(int layoutId,
//                                              @NotNull String message,
//                                              @NotNull ButtonParamsYes buttonParamsYes) {
        return new DialogParamsBuilder()
                .message(message)
                .layoutId(layoutId);
    }


    public static ButtonParams addButton(@NotNull String caption, @Nullable View.OnClickListener listener) {
        return new ButtonParams(caption, listener);
    }

//    public static ButtonParamsYes buttonYes(@NotNull String caption, @Nullable View.OnClickListener listener) {
//        return new ButtonParamsYes(caption, listener);
//    }

    // =============================================================================================
    static final class ButtonParamsYes extends ButtonParams {
        public ButtonParamsYes(@NotNull String caption, @Nullable View.OnClickListener listener) {
            super(caption, listener);
        }
    }


    // =============================================================================================
    static class ButtonParams {
        @NotNull public final String caption;
        @Nullable public final View.OnClickListener listener;

        public ButtonParams(@NotNull String caption, @Nullable View.OnClickListener listener) {
            this.caption = caption;
            this.listener = listener;
        }
    }
}
