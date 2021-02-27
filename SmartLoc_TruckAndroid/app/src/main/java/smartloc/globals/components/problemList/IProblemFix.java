package smartloc.globals.components.problemList;

import smartloc.info.infoForPhoneUser.controller.problems.EProblem;

public interface IProblemFix {
     public abstract void runFix (EProblem problem);
}
