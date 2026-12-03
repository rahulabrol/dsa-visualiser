# Pair with a given sum
::problem{difficulty=easy}

::statement
You are given an array `a` sorted in ascending order and a number `target`. Return the
indices `[i, j]` with `i < j` such that `a[i] + a[j] = target`. If no such pair exists, return
`[-1, -1]`. If there are several pairs, return any one of them.

::example
**Input:** `a = [1, 3, 4, 6, 9], target = 10`

**Output:** `[0, 4]`

1 + 9 = 10. `[2, 3]` (4 + 6) is also a correct answer.

::example
**Input:** `a = [2, 5, 8], target = 4`

**Output:** `[-1, -1]`

No two values add up to 4.

::example
**Input:** `a = [3, 3], target = 6`

**Output:** `[0, 1]`

::constraints
- 2 ≤ n ≤ 10^5
- −10^9 ≤ a[i], target ≤ 10^9
- `a` is sorted in ascending order

::hint
Checking every pair works, but takes O(n²) steps. How can the array being sorted help?

::hint
Put one pointer at the start and one at the end. If their sum is too small, which pointer
should move?

::hint
Too small: move the left pointer right, to a larger value. Too large: move the right pointer
left. Each move rules out one value for good.

::approach
Start with `left = 0` and `right = n - 1`. While `left < right`, look at
`sum = a[left] + a[right]`:

- If it equals `target`, return `[left, right]`.
- If it is smaller, `a[left]` cannot be part of any answer: even the largest value left,
  `a[right]`, is not enough. Move `left` right.
- If it is larger, `a[right]` cannot be part of any answer for the same reason. Move `right`
  left.

Every step removes one value, so there are at most n − 1 steps.

:::warning
Two values up to 10^9 add up to 2 × 10^9, which is too big for a 32-bit `int`. Add them as
64-bit numbers in C++ and Java.
:::

::solution{lang=cpp}
```cpp
#include <vector>
using namespace std;

vector<int> pairWithSum(const vector<int>& a, long long target) {
    int left = 0, right = (int)a.size() - 1;
    while (left < right) {
        long long sum = (long long)a[left] + a[right];
        if (sum == target) return {left, right};
        if (sum < target) left++;
        else right--;
    }
    return {-1, -1};
}
```

::solution{lang=java}
```java
static int[] pairWithSum(int[] a, long target) {
    int left = 0, right = a.length - 1;
    while (left < right) {
        long sum = (long) a[left] + a[right];
        if (sum == target) return new int[] {left, right};
        if (sum < target) left++;
        else right--;
    }
    return new int[] {-1, -1};
}
```

::solution{lang=python}
```python
def pair_with_sum(a, target):
    left, right = 0, len(a) - 1
    while left < right:
        total = a[left] + a[right]
        if total == target:
            return [left, right]
        if total < target:
            left += 1
        else:
            right -= 1
    return [-1, -1]
```

::complexity{time=O(n) space=O(1)}
