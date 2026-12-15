package leetcode;

public class 189 {
    public void rotate(int[] nums, int k) {
        int n = nums.length ;
        if(k>n){
            system.out.println("k is greater than the length of the array");
            return;
            int updatedindex = (i+k)%n;
            int temp = nums[i];
            nums[i] = nums[updatedindex];
            nums[updatedindex] = temp;  
            

        }


}
