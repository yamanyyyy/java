package yamanyy.com;

public class calculator {
    public double calculate(double num1, double num2, String operator){
        return switch(operator){
            case "+" -> num1 + num2;
            case "-" -> num1 - num2;
            case "*" -> num1 * num2;
            case "/" -> {
                if(num2 == 0){
                    throw new ArithmeticException("0では割り算できません");
                }
                yield num1 / num2;
            }
            default -> throw new IllegalArgumentException("不正な演算子です: '" + operator + "'. 使用可能な演算子は +, -, *, / です。");
        };
    }
}
