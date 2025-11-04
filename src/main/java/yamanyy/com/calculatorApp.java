package yamanyy.com;

import java.util.InputMismatchException;
import java.util.Scanner;


public class calculatorApp {
    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
       calculator calc = new calculator();
       historyManager hm = new historyManager("history.txt");
       hm.load();

       System.out.println("計算機");

        String operator;
        while (true) {
            try{
                System.out.println("１つ目の数値を入力してください");
                double num1 = sc.nextDouble();

                while (true) {
                    System.out.println("演算子を入力してください");
                    operator = sc.next();
                    
                    if(operator.equals("+") || operator.equals("-") || operator.equals("*") || operator.equals("/")){
                        break;
                    }else{
                        System.out.println("不正な演算子です。再入力してください");
                    }
                }

                System.out.println("２つ目の数値を入力してください");
                double num2 = sc.nextDouble();

                //計算処理を呼び出す
                double result = calc.calculate(num1, num2, operator);
                System.out.println("結果: " + result);

                hm.addRecord(num1 + " " + operator + " " + num2 + "=" + result);

            }catch(InputMismatchException e){
                System.out.println("数値ではない、もう一度入力して");
                sc.nextLine();
                continue;

            }catch(ArithmeticException | IllegalArgumentException e){
                System.out.println("入力エラーです: " + e.getMessage());
                continue;

            }

            System.out.println("もう一度計算しますか？(y/n)");
            String cont = sc.next();
            if(cont.equalsIgnoreCase("n")){;
                break;
            }
        }

        hm.showHistory();

        hm.save();

        System.out.println("終了します");

        sc.close();
    }
}
