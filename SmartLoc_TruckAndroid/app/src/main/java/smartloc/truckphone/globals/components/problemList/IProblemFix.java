package smartloc.truckphone.globals.components.problemList;

import smartloc.truckphone.info.infoForPhoneUser.controller.problems.EProblem;

public interface IProblemFix {
     public abstract void runFix (EProblem problem);
}
