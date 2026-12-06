# Count the swaps
::problem{difficulty=easy}

::statement
Bubble sort swaps two neighbours only when the left one is **greater** than the right one.
Given an array `a`, return how many swaps bubble sort makes to sort it in ascending order.

::visual{algo=bubble_sort input=3,1,2}

::example
**Input:** `a = [3, 1, 2]`

**Output:** `2`

First 3 and 1 swap, giving `[1, 3, 2]`. Then 3 and 2 swap, giving `[1, 2, 3]`.

::example
**Input:** `a = [1, 2, 3]`

**Output:** `0`

The array is already sorted, so nothing swaps.

::example
**Input:** `a = [2, 2, 1]`

**Output:** `2`

The two 2s never swap with each other, because neither is greater.

::constraints
- 1 ≤ n ≤ 1000
- −10^9 ≤ a[i] ≤ 10^9

::hint
You already know an algorithm that makes exactly these swaps. Run it and count.

::hint
Count a swap only when `a[j] > a[j + 1]`. Equal values must not be counted.

::hint
Each swap fixes exactly one pair of values that was out of order. So the answer is also the
number of pairs `i < j` with `a[i] > a[j]`.

::approach
Run bubble sort and add one to a counter every time it swaps. Stop early when a pass makes no
swaps, because the array is then sorted. The counter is the answer.

:::note
The last hint gives a second way to see it: the answer is the number of *inversions*. With
merge sort it can be counted in O(n log n), which you will meet later.
:::

::solution{lang=cpp}
```cpp
#include <utility>
#include <vector>
using namespace std;

// Sorts a in place and returns the number of swaps.
long long countSwaps(vector<int>& a) {
    long long swaps = 0;
    int n = a.size();
    for (int i = 0; i < n - 1; i++) {
        bool swapped = false;
        for (int j = 0; j < n - 1 - i; j++) {
            if (a[j] > a[j + 1]) {
                swap(a[j], a[j + 1]);
                swaps++;
                swapped = true;
            }
        }
        if (!swapped) break;
    }
    return swaps;
}
```

::solution{lang=java}
```java
// Sorts a in place and returns the number of swaps.
static long countSwaps(int[] a) {
    long swaps = 0;
    int n = a.length;
    for (int i = 0; i < n - 1; i++) {
        boolean swapped = false;
        for (int j = 0; j < n - 1 - i; j++) {
            if (a[j] > a[j + 1]) {
                int t = a[j];
                a[j] = a[j + 1];
                a[j + 1] = t;
                swaps++;
                swapped = true;
            }
        }
        if (!swapped) break;
    }
    return swaps;
}
```

::solution{lang=python}
```python
# Sorts a in place and returns the number of swaps.
def count_swaps(a):
    swaps = 0
    n = len(a)
    for i in range(n - 1):
        swapped = False
        for j in range(n - 1 - i):
            if a[j] > a[j + 1]:
                a[j], a[j + 1] = a[j + 1], a[j]
                swaps += 1
                swapped = True
        if not swapped:
            break
    return swaps
```

::complexity{time=O(n²) space=O(1)}
