import java.util.ArrayList;
import java.util.List;

public class test {
     static  List<List<Integer>> lists = new ArrayList<>();
    public static void main(String[] args) {
        int[] arr = new int[]{1,2,3,4};
        int[] brr = new int[]{2,2,2,2};

        backtrace(arr,new ArrayList<>(),0);
        System.out.println(lists);

    }
    public static void backtrace(int[] arr,List<Integer> list,int index){
        if(list.size()==3){
            if(!lists.contains(list)){
                lists.add(new ArrayList<>(list));
            }

        }
        if(index== arr.length){
            return ;
        }
        for(int i=0;i<arr.length;i++){
            if(!list.contains(arr[i])){
                list.add(arr[i]);
                backtrace(arr,list,index+1);
                list.remove(list.size()-1);
            }
        }
    }

}
