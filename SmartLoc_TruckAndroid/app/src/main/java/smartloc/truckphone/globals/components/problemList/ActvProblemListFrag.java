package smartloc.truckphone.globals.components.problemList;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;

public class ActvProblemListFrag {

    private IProblemFix iProblemFix;
    private EProblem myProblem;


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

     public void fixProblem () {
         iProblemFix.runFix(myProblem);
     }
}
