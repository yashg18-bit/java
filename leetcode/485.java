package leetcode;

public class 485{
    public int findMaxConsecutiveOnes(int[] nums) {
        int maxCount = 0;
        int count = 0;

        for (int num : nums) {
            if (num == 1) {
                count++;
                maxCount = Math.max(maxCount, count);
            } else {
                count = 0;
            }
        }

        return maxCount;
    }
    
}
// time complexity: O(n), where n is the length of the input array nums. We iterate through the array once, performing constant time operations for each element.
// space complexity: O(1), as we use a fixed amount of extra space regardless of the input size. We only maintain a few integer variables to keep track of counts.
//most optim