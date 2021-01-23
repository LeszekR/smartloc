package smartloc.globals.components.taskRunner.functionalityTests;

import org.junit.Test;

import smartloc.exceptions.MException;
import smartloc.unitTestTools.EUnitTestException;


public class TaskRunnerFunc_runOnStart_Test extends TaskRunnerFunc {


    // RUN INSTANTLY IF RUN-ON-START
    // ============================================================================================
    /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c01_notActiveTask__whenEnabled__taskStartsRunning} */
//    @Test
//    public void c07_runOnStart_withNoTaskRestart__doesntRunTaskInstantly() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} cases: 4,5,6 */
//    @Test
//    public void c08_runOnStart_withTaskRestart__runsTaskInstantly() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    /** TESTED IN: {@link TaskRunnerFunc_EnableDisable_Test#c11_enableShorter_enableLonger__withRestart_withNoRestart__runsTasks_atProperTimes} cases: 4,5,6 */
//    @Test
//    public void c09_withVoid_enabledWithRunOnStart__runsImmediately() {
//        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
//    }

    @Test
    public void c10_withNotVoid__enabledWithRunOnStart__runsMaxAfter2S_andWithNewValue() {
        // TODO TU PRZERWAŁEM - kontynuować po kolei functionalityTests
        throw MException.get(EUnitTestException.UNIPLEMENTED_TEST, TAG);
    }
}
