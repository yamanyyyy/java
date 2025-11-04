package yamanyy.com;

import java.io.*;
import java.util.*;

//履歴の管理
public class historyManager {

    private final String filePath; //履歴ファイルの保存場所
    private final List<String> history; //メモリ上のリスト一覧
    
    public historyManager(String filePath){
        this.filePath = filePath;
        this.history = new ArrayList<>();
    }

    //create:履歴の追加
    public void addRecord(String record){
        history.add(record);
    }

    //read:履歴を保存
    public void save(){
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for(String record : history){
                bw.write(record);
                bw.newLine();
            }
        } catch(IOException e) {
            System.out.println("履歴の保存に失敗" + e.getMessage());
        }
    }

    //read:履歴を読み込む
    public void load(){
        File file = new File(filePath);
        if(!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            while ((line = br.readLine()) != null) {
                history.add(line);
            }
        } catch (IOException e) {
            System.out.println("履歴の読み込みに失敗しました: " + e.getMessage());
        }
    }

    //read:履歴を表示
    public void showHistory(){
        if(history.isEmpty()){
            System.out.println("履歴はありません");
            return;
        }
        System.out.println("===計算履歴===");
        for (String record : history){
            System.out.println(record);
        }
    }

    //deleate:履歴削除
    public void clear(){
        File file = new File(filePath);
        if(file.exists()){
            file.delete();
            System.out.println("履歴を削除しました");
        }
    }

    //read:履歴リストの参照
    public List<String> getHistoryList() {
        return history;
    }

}
