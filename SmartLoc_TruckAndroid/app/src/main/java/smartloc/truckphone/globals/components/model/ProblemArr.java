package smartloc.truckphone.globals.components.model;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import androidx.annotation.Nullable;
import smartloc.truckphone.info.infoForPhoneUser.view.dialogs.DialogFrag_Problems;
import smartloc.truckphone.main.controller.requirements.EProblem;

import static smartloc.truckphone.globals.configuration.StringConstants.SAVED_LIST_SEPARATOR;

public final class ProblemArr extends ArrayList<EProblem> {

    @Nullable
    public String convertToString() {
        if (size() == 0)
            return null;

        StringBuilder sb = new StringBuilder();
        for (EProblem problem : this)
            sb.append(SAVED_LIST_SEPARATOR).append(problem.ordinal());

        return sb.substring(SAVED_LIST_SEPARATOR.length());
    }

    public void restoreFromString(@Nullable String problemIdsStr) {
        if (problemIdsStr == null)
            clear();

        else {
            String[] problemStrArr = problemIdsStr.split(SAVED_LIST_SEPARATOR);
            for (String ordinalStr : problemStrArr)
                add(EProblem.values()[Integer.parseInt(ordinalStr)]);
        }
    }

//    public void replaceWithNewArray(@Nullable Collection<? extends EProblem> problems){
//        clear();
//        if (problems == null)
//            return;
//        addAll(problems);
//    }

    public void addAllElementsUnique(@Nullable Collection<? extends EProblem> problems) {
        if (problems == null)
            return;

        for (EProblem problem : problems)
            if (!contains(problem))
                add(problem);
    }

    public boolean containsAny(@Nullable EProblem[] eProblemTemplate) {
        if (eProblemTemplate == null)
            return false;

        for (EProblem problem : this)
            for (EProblem templateProblem : eProblemTemplate)
                if (problem == templateProblem)
                    return true;
        return false;
    }

    public boolean containsNone(@Nullable EProblem[] eProblemTemplate) {
        return !containsAny(eProblemTemplate);
    }

    public boolean containsOnly(@NotNull EProblem... problems) {
        if (size() > problems.length)
            return false;

        List<EProblem> problemList = Arrays.asList(problems);
        for (EProblem problem : this)
            if (!problemList.contains(problem))
                return false;

        return true;
    }

    public boolean missesElementFrom(@Nullable ProblemArr otherProblemArr) {
        if (otherProblemArr == null)
            return false;

        if (otherProblemArr.size() > this.size())
            return true;

        for (EProblem problem : otherProblemArr)
            if (!this.contains(problem))
                return true;

        return false;
    }

    public ProblemArr prepForProblemList() {
        return this
                .removeDependantFromParents()
                .replaceUmbrellas()
                .sorted();
    }

    /**
     * Prepares this <tt>ProblemList</tt> to be shown to the user in {@link DialogFrag_Problems}:
     * <ul>
     *     <li>Removes {@link EProblem}s that depend on other <tt>EProblems</tt> who were found too,
     *     <li>sorts the <tt>EProblems</tt> according to order defined in {@link EProblem} - so the
     *     user will see <tt>EProblems</tt> that need to be solved first at the top of the list.
     * </ul>
     * <br><b>PURPOSE</b>:<br><tt>ProblemArr</tt> eventually will serve as source of problems shown to the user who
     * will be expected  to fix them. After call to <tt>prepForProblemList()</tt> the user will
     * not try and solve a problem that depends on another which is still unsolved.
     * <br><br><b>WARNING</b>:<br>Since problems dependant on others will not show they will persist (the user
     * will not fix them). Hence it is vital to refresh {@link DialogFrag_Problems} in each
     * <tt>onResume()</tt> to bring up problems that possibly had been hidden here, and should be
     * shown now once their <tt>hidingParents</tt> were solved.
     *
     * @return this <tt>ProblemArr</tt> object purged of children dependent on other EProblems found
     * here and sorted by the order the user should solve the <tt>EProblems</tt>
     */
    @NotNull
    private ProblemArr removeDependantFromParents() {
        ProblemArr hideProblems = null;

        // Remove EProblems that depend on other EProblems.
        // We do not want such EProblems to appear separately in ProblemList because the user
        // cannot do anything about them until they solve the parent-EProblems.
        // WARNING: make sure that ProblemList is refreshed in each onResume so whenever a
        // parent problem is solved, and its child-problem persists the child-problem is immediately
        // shown to the user
        for (EProblem problem : this) {
            if (this.containsAny(problem.getHidingParents())) {
                if (hideProblems == null)
                    hideProblems = new ProblemArr();
                hideProblems.add(problem);
            }
        }
        if (hideProblems != null) this.removeAll(hideProblems);

        return this;
    }

    /**
     * Replaces problems that should be presented to the user in {@link DialogFrag_Problems} under
     * umbrella-<tt>EProblem</tt> containing multiple <tt>EProblems</tt> with the umbrella.
     * <br><br>This way the user will be presented with just one <tt>EProblem</tt> to fix whenever
     * the fix is the same, or requires group action for given group of <tt>EProblems</tt>. The user
     * will be spared dealing with each ingredient problem of the group separately and the list
     * of problems shown in <tt>DialogFrag_Problems</tt> will be shorter.
     * <br><br>EXAMPLE:
     * <ul>
     *     <li>
     *         group ={{@link EProblem#PERMISSION_NET_OFF}, {@link EProblem#PERMISSION_NET_OFF}}
     *         <br>umbrella = {@link EProblem#PERMISSIONS_ANY_OFF}
     * </ul>
     */
    private ProblemArr replaceUmbrellas() {
        ProblemArr hideProblems = null;
        ProblemArr umbrellas = null;
        EProblem umbrellaToShowToUser;

        for (EProblem problem : this) {
            umbrellaToShowToUser = problem.getUmbrellaToShowToUser();

            if (umbrellaToShowToUser == null)
                continue;

            if (umbrellas == null)
                umbrellas = new ProblemArr();

            if (!umbrellas.contains(umbrellaToShowToUser)) {
//            if (!this.contains(umbrellaToShowToUser)) {
//                if (umbrellas == null)
//                    umbrellas = new ProblemArr();
                umbrellas.add(umbrellaToShowToUser);
            }

            if (hideProblems == null)
                hideProblems = new ProblemArr();
            hideProblems.add(problem);
        }
        if (hideProblems != null) this.removeAll(hideProblems);
        if (umbrellas != null) this.addAll(umbrellas);

        return this;
    }

    private ProblemArr sorted() {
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
