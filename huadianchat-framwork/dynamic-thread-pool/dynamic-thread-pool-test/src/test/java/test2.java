import java.util.LinkedList;
import java.util.Queue;

public class test2 {
    public static void main(String[] args) {
        int[] nums = new int[]{1,3,-1,-3,5,3,6,7};
        int k = 3;
        System.out.println(maxValue(nums, k));
    }
    public static int maxValue(int[] nums,int k){
        int len = nums.length-k+1;
        int[] arr = new int[len];
        Queue<Integer> queue = new LinkedList<Integer>();
        for(int i=0, j=1-k;i<nums.length;i++){
           if(j>=0&&queue.peek()==nums[i-1]){
               queue.poll();
           }
           while(!queue.isEmpty()&&queue.peek()<nums[i]){
               queue.poll();
           }
           queue.offer(nums[i]);
           if(j>=0){
               arr[j] = queue.peek();
           }
           j++;

        }
        int max = 0;
        for(int i=0;i<k;i++){
            max = Math.max(max,arr[i]);
        }
        return max;
    }
}
