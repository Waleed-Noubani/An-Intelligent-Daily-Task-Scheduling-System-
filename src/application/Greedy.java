package application;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class Greedy {

    private Task[] tasks;
    private Task[] sortedTasks; // نحفظ المهام المرتبة
    private double totalTime;
    
    private ArrayList<Task> selectedTasks;
    private int totalValue;
    private double totalTimeUsed;

    public Greedy(Task[] tasks, double totalTime) {
        this.tasks = tasks;
        this.totalTime = totalTime;
        this.selectedTasks = new ArrayList<>();
        this.totalValue = 0;
        this.totalTimeUsed = 0;
    }

    public void solve() {
        sortedTasks = Arrays.copyOf(tasks, tasks.length);
//        Arrays.sort(sortedTasks, Comparator.comparingDouble(Task::getEfficiency).reversed()); //يعني ترتيب تنازلي 
    	quickSort(sortedTasks, 0, sortedTasks.length - 1); // البيانات شبه عشوائية


        for (Task task : sortedTasks) {
            if (totalTimeUsed + task.getTime() <= totalTime) {
                selectedTasks.add(task);
                totalTimeUsed += task.getTime();
                totalValue += task.getValue();
            }
        }
    }

    public ArrayList<Task> getSelectedTasks() {
        return selectedTasks;
    }

    public int getTotalValue() {
        return totalValue;
    }

    public double getTotalTimeUsed() {
        return totalTimeUsed;
    }
    
    public Task[] getSortedTasks() {
        return sortedTasks;
    }
    
//    نختار عنصر اسمه Pivot، ونقسّم المصفوفة إلى:
//    	عناصر أكبر منه
//    	عناصر أصغر منه
//    	ثم نكرّر العملية بشكل متعاود (Recursive)         O(n log n)   
    public void quickSort(Task[] arr, int low, int high) {

        if (low < high) {

            double pivot = arr[high].getEfficiency(); //  8 = عشوائي
            int i = low - 1;

            for (int j = low; j < high; j++) {                 
                if (arr[j].getEfficiency() >= pivot) { // 4 20 9 6 15 1 14 8 تنازلي
                    i++;

                    // swap
                    Task temp = arr[i];
                    arr[i] = arr[j];
                    arr[j] = temp;
                }
            }                            // 6 1 4 8 9 20 15 14 : <-- 8 -->

            // swap pivot
            Task temp = arr[i + 1];
            arr[i + 1] = arr[high];
            arr[high] = temp;

            int pivotIndex = i + 1;

            quickSort(arr, low, pivotIndex - 1); // 6 1 4 8
            quickSort(arr, pivotIndex + 1, high); // 9 20 15 14
        }
    }

}