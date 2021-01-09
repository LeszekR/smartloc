package smartloc.globals.components.taskRunner.testImplementation;

import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;

import javax.annotation.Nullable;

import lombok.Getter;

import static smartloc.globals.components.test_helpers.TestUtils.getTimeMsNs;

public class FakeTaskOwner {

    @Getter public static LinkedList<Enum<?>> tasksList = new LinkedList<Enum<?>>();

    public void VOID_1_action() {print(EFakeTask.VOID_1, null);}
    public void INPUT_1_NREPS_action(Integer input) {print(EFakeTask.INPUT_1_NREPS_2, input);}
    public void INPUT_2_action(Integer input) {print(EFakeTask.INPUT_2, input);}
    public void VOID_3_NREPS_1_STORETIME_action() {print(EFakeTask.VOID_3_NREPS_1_STORETIME, null);}


    public static void print(@NotNull Enum<?> taskId, @Nullable Object input) {
        tasksList.add(taskId);
        System.out.println("\t--> time: " + getTimeMsNs() + ", input: " + (input == null ? "void" : input) + ", task: " + taskId);
    }
}
