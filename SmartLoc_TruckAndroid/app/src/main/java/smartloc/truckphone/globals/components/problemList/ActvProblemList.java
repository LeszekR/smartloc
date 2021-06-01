package smartloc.truckphone.globals.components.problemList;

import android.os.Bundle;

import javax.inject.Inject;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;
import smartloc.truckphone.main.controller.main.Main;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.info.infoForPhoneUser.controller.problems.ProblemFixer;

public class ActvProblemList extends BaseActivity implements IProblemFix {


    private final String TAG = getClass().getSimpleName();

    @Inject
    ProblemFixer problemFixer;


    // ==============================================================================================
    @Override
    public void onCreate (Bundle savedInstancState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstancState);
    }


    @Override
    protected int getLayoutID() {
//        return R.layout......;
        // TODO: restore => throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
        // TODO 9: remove temp stub!
        return -1;
    }

    //     resource must have scrollable view of reminder fragments - problem list can be long;

    public void onStart(String txt, ProblemArr problems) {
        // onStart_PROBLEM_LIST_ACTV (txt, Enum.PROBLEMS problems[]) {
        //     // (follow sheet "problem_list" here);
        //     … show txt as prompt in the window;
        //     … pass problems to be shown in THIS.onStart_PROBLIST;
        //     … THIS.show activity;
        //     for each problem in problems[];
        //         ANDROID.onCreate_PROBLEM_LIST_FRAG (problem);
     }

     // =============================================================================================
    public void runFix(EProblem problem) {
        problemFixer.fix(problem);
    }
}
