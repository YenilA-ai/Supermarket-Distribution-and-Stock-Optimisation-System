
package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SortingManager {

    public static List<Map.Entry<String, Integer>> mergeSort(
            List<Map.Entry<String, Integer>> entries,
            boolean descending) {

        if (entries == null) {
            throw new IllegalArgumentException(
                    "List cannot be null."
            );
        }

        List<Map.Entry<String, Integer>> result =
                new ArrayList<>(entries);

        if (result.size() <= 1) {
            return result;
        }

        mergeSort(result, 0, result.size() - 1, descending);

        return result;
    }

    private static void mergeSort(
            List<Map.Entry<String, Integer>> entries,
            int left,
            int right,
            boolean descending) {

        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeSort(entries, left, middle, descending);
        mergeSort(entries, middle + 1, right, descending);

        merge(entries, left, middle, right, descending);
    }

    private static void merge(
            List<Map.Entry<String, Integer>> entries,
            int left,
            int middle,
            int right,
            boolean descending) {

        List<Map.Entry<String, Integer>> temporary =
                new ArrayList<>();

        int first = left;
        int second = middle + 1;

        while (first <= middle && second <= right) {

            int firstValue = entries.get(first).getValue();
            int secondValue = entries.get(second).getValue();

            boolean takeFirst;

            if (descending) {
                takeFirst = firstValue >= secondValue;
            } else {
                takeFirst = firstValue <= secondValue;
            }

            if (takeFirst) {
                temporary.add(entries.get(first));
                first++;
            } else {
                temporary.add(entries.get(second));
                second++;
            }
        }

        while (first <= middle) {
            temporary.add(entries.get(first));
            first++;
        }

        while (second <= right) {
            temporary.add(entries.get(second));
            second++;
        }

        for (int i = 0; i < temporary.size(); i++) {
            entries.set(left + i, temporary.get(i));
        }
    }
}
