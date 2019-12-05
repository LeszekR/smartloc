package smartloc.truckPhone.components.problemList;

import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;

public class ActvProblemListFrag {

    private IProblemFix iProblemFix;
    private Problems myProblem;

    // ----------------------------------------------------------------------------------------------
    // onCreate (Enum.PROBLEMS problem) {
    //     iProblemFix = ...ActvProblemList ... (the parent activity)
    //     myProblem = problem;
    //
    // ...if_problem_has_Fix_callback () {
    //     ... show Fix_problem button;
    //      ... or make this fragment clickable
    //     }
    //     string problemName;
    // }

    // ----------------------------------------------------------------------------------------------
     public void fixProblem () {
         iProblemFix.runFix(myProblem);
     }
}
