package smartloc.globals.components.problemList;

import java.util.ArrayList;

import smartloc.info.infoForPhoneUser.controller.problems.EProblems;

public final class ProblemArr extends ArrayList<EProblems> {

    public boolean containsAny(EProblems[] eProblemsTemplate) {
        for (EProblems problem : this)
            for (EProblems templateProblem : eProblemsTemplate)
                if (problem == templateProblem)
                    return true;
        return false;
    }

    public boolean containsNone(EProblems[] eProblemsTemplate){
        return !containsAny(eProblemsTemplate);
    }
}
