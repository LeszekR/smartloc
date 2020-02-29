package smartloc.truckPhone.components.taskRunner;

public interface TaskRunnerListener<T> {
    public void runAllTasks(T input);
}
