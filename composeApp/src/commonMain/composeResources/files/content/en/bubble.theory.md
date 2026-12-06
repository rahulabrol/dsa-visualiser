# Bubble sort

## The idea
Walk through the array and compare each pair of neighbours. If they are in the wrong order,
swap them. Repeat until a full pass makes no swaps.

::visual{algo=bubble_sort input=3,1,2}

---

## Why it works
In each pass, the largest value not yet placed keeps winning its comparisons, so it moves
all the way to the right end. After pass 1 the largest value is in place, after pass 2 the
second largest, and so on.

:::tip
Watch the tallest bar: it travels right until it reaches the end.
:::

::visual{algo=bubble_sort input=8,1,4,2,5,3}

---

## The code
```
for i from 0 to n - 2
    swapped = false
    for j from 0 to n - 2 - i
        if a[j] > a[j + 1]
            swap a[j] and a[j + 1]; swapped = true
    a[n - 1 - i] is now in place
    if not swapped: stop, the rest is sorted
```

This is the same pseudocode the visualiser highlights as it runs.

The inner loop gets shorter each pass, because the end of the array is already sorted.

---

## Cost
- **Worst case O(n²)**: a reversed array needs every swap.
- **Best case O(n)**: on a sorted array, the first pass makes no swaps and the loop stops.
- **Space O(1)**: it sorts in place.
- **Stable**: equal values never swap, so they keep their order.

::visual{algo=bubble_sort input=1,2,3,4,5}

:::note
On the sorted array above, one pass with no swaps is enough.
:::
