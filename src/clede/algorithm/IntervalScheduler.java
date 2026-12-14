package clede.algorithm;

import clede.model.ServiceWindow;

public class IntervalScheduler {
    /**
     * Earliest finish first maximizes the number of non-overlapping windows.
     * The input is cloned so scheduling does not change the vehicle's original
     * list of candidate windows.
     */
    public static ServiceWindow[] select(ServiceWindow[] input) {
        ServiceWindow[] sorted = input.clone();
        for (int i = 1; i < sorted.length; i++) {
            ServiceWindow key = sorted[i];
            int j = i - 1;
            while (j >= 0 && (sorted[j].end > key.end ||
                    (sorted[j].end == key.end && sorted[j].id > key.id))) {
                sorted[j + 1] = sorted[j]; j--;
            }
            sorted[j + 1] = key;
        }
        ServiceWindow[] chosen = new ServiceWindow[input.length];
        int count = 0, finish = 0;
        // Select the first window that starts after the previous one finishes.
        for (int i = 0; i < sorted.length; i++) {
            if (sorted[i].start >= finish) {
                chosen[count++] = sorted[i]; finish = sorted[i].end;
            }
        }
        ServiceWindow[] result = new ServiceWindow[count];
        System.arraycopy(chosen, 0, result, 0, count);
        return result;
    }
}
