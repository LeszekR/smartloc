package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import org.jetbrains.annotations.Nullable;

import androidx.annotation.NonNull;
import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.info.infoForPhoneUser.controller.Reminders;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.Dialogs;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;

public class InstrTestReminders extends Reminders {

   public InstrTestReminders(
           @NonNull AppState appState,
           @NonNull Util util,
           @NonNull Dialogs dialogs,
           @NonNull ReqsStorage reqsStorage) {
      super(appState, util, dialogs, reqsStorage);
   }

   @Override
   public void setProblemsAndSave(@Nullable ProblemArr newProblems) {
      super.setProblemsAndSave(newProblems);
   }
}
