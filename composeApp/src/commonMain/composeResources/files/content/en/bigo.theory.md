# Big-O and complexity

## Why count steps?
Seconds depend on the computer. Instead, we count how the **number of steps** grows as the
input gets bigger. If the input size is *n*, Big-O describes that growth while ignoring
constant factors.

---

## Constant time: O(1)
Reading one element of an array takes the same time whether the array holds 10 values or
10 million.

```
value = a[5]
```

---

## Linear time: O(n)
Looking at every element once grows in step with *n*: twice the input, about twice the work.

```
total = 0
for i from 0 to n - 1
    total = total + a[i]
```

---

## Quadratic time: O(n²)
A loop inside a loop over the same input does about *n* × *n* steps. Doubling the input makes
it about four times slower.

```
for i from 0 to n - 1
    for j from 0 to n - 1
        compare a[i] and a[j]
```

:::tip
Bubble sort works like this. Watch how many comparisons it needs, even for six values.
:::

::visual{algo=bubble_sort input=6,5,4,3,2,1}

---

## Drop constants and smaller terms
*3n + 5* steps is still **O(n)**, and *n² + n* is **O(n²)**. For large *n*, the biggest term
decides the growth.

::diagram{name=growth}

- O(1) < O(log n) < O(n) < O(n log n) < O(n²)
- Big-O usually describes the **worst case**, unless we say otherwise.
