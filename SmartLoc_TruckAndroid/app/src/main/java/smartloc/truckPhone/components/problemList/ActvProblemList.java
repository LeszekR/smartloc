package smartloc.truckPhone.components.problemList;

import android.os.Bundle;

import javax.inject.Inject;

import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.ProblemFixer;
import smartloc.truckPhone.info.infoForPhoneUser.controller.problems.Problems;
import smartloc.truckPhone.main.controller.main.Main;

public class ActvProblemList extends BaseActivity implements IProblemFix {


    private final String TAG = getClass().getSimpleName();

    @Inject
    ProblemFixer problemFixer;


    // =============================================================================================
    @Override
    public void onCreate (Bundle savedInstancState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstancState);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected int getLayoutID() {
//        return R.layout......;
        throw MException.get(EProdException.NOT_IMPLEMENTED_METHOD, TAG);
    }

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

     // ============================================================================================
    public void runFix(Problems problem) {
        problemFixer.fix(problem);
    }
}
