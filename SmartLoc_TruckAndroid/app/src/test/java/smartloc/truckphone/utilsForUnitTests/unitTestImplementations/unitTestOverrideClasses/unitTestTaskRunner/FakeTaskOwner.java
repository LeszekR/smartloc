package smartloc.truckphone.utilsForUnitTests.unitTestImplementations.unitTestOverrideClasses.unitTestTaskRunner;

import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;

import javax.annotation.Nullable;

import lombok.Getter;

import static smartloc.truckphone.test_helpers.TestUtils.getTimeMsNs;

public class FakeTaskOwner {

    @Getter public static LinkedList<Enum<?>> tasksList = new LinkedList<Enum<?>>();

    public void VOID_1_UNLIMIT_action() {
        print(EFakeTask.VOID_1_UNLIMIT, null);
    }

    public void VOID_1_NREPS_2_action() {
        print(EFakeTask.VOID_1_NREPS_2, null);
    }

    public void INPUT_1_UNLIMIT_action(Integer input) {
        print(EFakeTask.INPUT_1_UNLIMIT, input);
    }

    public void INPUT_2_NREPS_2_action(Integer input) {
        print(EFakeTask.INPUT_2_NREPS_2, input);
    }

    public void INPUT_2_UNLIMIT_action(Integer input) {
        print(EFakeTask.INPUT_2_UNLIMIT, input);
    }

    public void VOID_3_NREPS_1_action() {
        print(EFakeTask.VOID_3_NREPS_1, null);
    }

    public void VOID_4_PERMANENT_action() {
        print(EFakeTask.VOID_4_PERMANENT, null);
    }


    public static void print(@NotNull Enum<?> taskId, @Nullable Object input) {
        tasksList.add(taskId);
        System.out.println("\t!!! --> time: " + getTimeMsNs() + ", input value: " + (input == null ? "void" : input) + ", task  : " + taskId);
    }

    public static void printTaskList() {
        System.out.println("---- FakeTaskOwner.taskList: ------------------------------");
        for (Enum<?> id : tasksList)
            System.out.println("\t" + id);
        System.out.println("-----------------------------------------------------------");
    }
}
