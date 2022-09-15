package smartloc.truckphone.main.controller.requirements;

import androidx.annotation.Nullable;
import lombok.AllArgsConstructor;
import smartloc.truckphone.globals.components.model.ProblemArr;

@AllArgsConstructor
public class RequirementsProblems {
   @Nullable public ProblemArr appProblems;
   @Nullable public ProblemArr serverProblems;
   @Nullable public ProblemArr locatingProblems;
   @Nullable public ProblemArr reminderProblems;

   public void removeProblem(EProblem problem) {
      if (appProblems != null) appProblems.remove(problem);
      if (serverProblems != null) serverProblems.remove(problem);
      if (locatingProblems != null) locatingProblems.remove(problem);
      if (reminderProblems != null) reminderProblems.remove(problem);
   }
}
