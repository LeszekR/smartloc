package smartloc.globals.components.problemList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import androidx.annotation.Nullable;
import smartloc.info.infoForPhoneUser.controller.problems.EProblem;

public final class ProblemArr extends ArrayList<EProblem> {

    public boolean containsAny(@Nullable EProblem[] eProblemTemplate) {
        if (eProblemTemplate == null)
            return false;

        for (EProblem problem : this)
            for (EProblem templateProblem : eProblemTemplate)
                if (problem == templateProblem)
                    return true;
        return false;
    }

    public boolean containsNone(@Nullable EProblem[] eProblemTemplate){
        return !containsAny(eProblemTemplate);
    }

    /**
     * Removes {@link EProblem} that depend on other <tt>EProblem</tt> who were found too.
     * <br><br><tt>ProblemArr</tt> eventually will serve as source of problems shown to the user who
     * will be expected  to fix them. After call to <tt>withoutChildren()</tt> the user will
     * not try and solve a problem that depends on another which is still unsolved.
     * <br><br>Yet because problems dependant on others will not show then they will persist (the user
     * will not fix them), hence it is vital to
     * refresh {@link ActvProblemList} in each <tt>onResumed()</tt> to bring up problems that possibly
     * had been hidden here, and should be shown now once their <tt>hidingParents</tt> were solved.
     * @return this <tt>ProblemArr</tt> object purged of children dependent on other found problems
     */
    public ProblemArr withoutChildren() {
        ProblemArr hideProblems = null;
        for (EProblem problem : this){
            if (this.containsAny(problem.getHidingParents())){
                if (hideProblems == null)
                    hideProblems = new ProblemArr();
                hideProblems.add(problem);
            }
        }
        if (hideProblems != null) this.removeAll(hideProblems);
        return this;
    }

    public ProblemArr sorted(){
        Collections.sort(this, problemSorter);
        return this;
    }

    private final Comparator<EProblem> problemSorter = new Comparator<EProblem>() {
        @Override
        public int compare(EProblem a, EProblem b) {
            if (a.getSortOrder() == b.getSortOrder())
                throw new RuntimeException(
                        "EProblem must have unique sortOrder for every item, now it has: " +
                                a.name() + ": " + a.getSortOrder() + ", " + b.name() + ": " + b.getSortOrder()
                );
            return a.getSortOrder() > b.getSortOrder() ? 1 : -1;
        }
    };
}
