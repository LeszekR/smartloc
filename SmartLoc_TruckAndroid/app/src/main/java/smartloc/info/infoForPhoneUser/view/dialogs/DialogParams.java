package smartloc.info.infoForPhoneUser.view.dialogs;

import android.content.DialogInterface;
import android.view.View;

import lombok.Builder;

@Builder
class DialogParams {
    @Builder.Default public final String txtYes = null;
    @Builder.Default public final String txtNo = null;
    @Builder.Default public final String txtCancel = null;
    @Builder.Default public final DialogInterface.OnClickListener listenerYes = null;
    @Builder.Default public final DialogInterface.OnClickListener listenerNo = null;
    @Builder.Default public final DialogInterface.OnClickListener listenerCancel = null;
    @Builder.Default public final View view = null;
    @Builder.Default public final boolean cancelable = false;
}
