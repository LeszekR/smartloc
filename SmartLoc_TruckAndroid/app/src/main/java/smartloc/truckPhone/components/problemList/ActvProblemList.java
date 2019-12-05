package smartloc.truckPhone.components.problemList;

import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;

public class ActvProblemList implements IProblemFix {

    //     resource must have scrollable view of reminder fragments - problem list can be long;

    public void onStart(String txt, Problems problems[]) {
        // onStart_PROBLEM_LIST_ACTV (txt, Enum.PROBLEMS problems[]) {
        //     // (follow sheet "problem_list" here);
        //     … show txt as prompt in the window;
        //     … pass problems to be shown in THIS.onStart_PROBLIST;
        //     … THIS.show activity;
        //     for each problem in problems[];
        //         ANDROID.onCreate_PROBLEM_LIST_FRAG (problem);
     }

    public void runFix(Problems problem) {
        ProblemFixer.fix(problem);
    }
}
