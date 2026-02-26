package application;

import java.util.ArrayList;

public class Knapsack {
	private Task[] tasks;
	private double totalTime; // الوقت الأصلي (مثلاً 8.0)
	private int totalTimeMullt; // الوقت بعد الضرب في 2 (مثلاً 16)
	private int[][] dp;
	//
	private int totalValue;
	private double totalTimeUsed;
	private ArrayList<Task> resultTasks;


	public Knapsack(Task[] tasks, double totalTime) {
		this.tasks = tasks;
		this.totalTime = roundTotalTime(totalTime);
		this.totalTimeMullt = (int) (totalTime * 2);
		this.dp = new int[totalTimeMullt + 1][tasks.length + 1];
		this.resultTasks = new ArrayList<>();
		this.totalValue = 0;
		this.totalTimeUsed = 0;
	}

	
	public void solve() {
		int n = tasks.length;

		for (int i = 1; i <= n; i++) { // بلف عالمهام
			int taskTime = (int) (tasks[i - 1].getTime() * 2); // 3.5 × 2 = 7
			int taskValue = tasks[i - 1].getValue(); // مثلاً: 10

			for (int w = 1; w <= totalTimeMullt; w++) {  // بلف عالوقت
				// هل المهمة تدخل في الوقت المتاح؟
				if (taskTime <= w) {
					dp[w][i] = Math.max(dp[w][i - 1], taskValue + dp[w - taskTime][i - 1]);

				} else {
					// ناخد القيمة من المهام السابقة
					dp[w][i] = dp[w][i - 1];
				}
			}
		}

		backtrack();
	}

	private void backtrack() {
		int w = totalTimeMullt; // نبدأ من آخر صف
		int i = tasks.length; // نبدأ من آخر عمود
		while (i > 0 && w > 0) {

			if (dp[w][i] != dp[w][i - 1]) { // هل القيمة اختلفت عن العمود اللي قبل؟
				resultTasks.add(tasks[i - 1]);
				totalValue += tasks[i - 1].getValue();
				totalTimeUsed += tasks[i - 1].getTime();
				// ننقص الوقت (بعد الضرب في 2)
				w -= (int) (tasks[i - 1].getTime() * 2);
			}
			i--; // ننتقل للعمود اللي قبل)
		}
	}
	
	 private double roundTotalTime(double totalTime) {
	        return Math.round(totalTime * 2.0) / 2.0;
	    }

	public ArrayList<Task> getSelectedTasks() {
		return resultTasks;
	}

	public int getTotalValue() {
		return totalValue;
	}

	public double getTotalTimeUsed() {
		return totalTimeUsed;
	}

	public int[][] getDPTable() {
		return dp;
	}

	public double getOriginalTotalTime() {
		return totalTime;
	}

	public String getRecurrenceRelation() {
		return "DP[w][i] = max( DP[w][i-1] , " + "    value[i] + DP[w - time[i]][i-1])\n\n" + "Where:\n"
				+ "- w: available time\n" + "- i: number of tasks \n"
				+ "- DP[w][i-1]: Best value without taking task i\n"
				+ "- value[i] + DP[w - time[i]][i-1]: Best value if we take task i\n";
	}
}
