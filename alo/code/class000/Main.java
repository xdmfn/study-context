package class000;

public class Main {

    public boolean canJump(int[] nums) {
        int n = nums.length;
        int i = 0;
        int next = -1;
        while(i<n){
            if(i == next){
                return false;
            }
            next = i + nums[i];
            for(int j=i+1;j<=i+nums[i];j++){
                next = Math.max(next,j+nums[j]);
            }
            i = next;
        }
        return true;
    }

}
