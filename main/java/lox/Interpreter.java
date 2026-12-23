package lox;

import java.lang.Object;

class Interpreter implements Expr.Visitor<Object> {
  void interpret(Expr expr) {
    try {
      Object obj = evaluate(expr);
      System.out.println("\nevaluation result:");
      System.out.println(toString(obj));
    } catch (RuntimeError e) {
      Lox.runtimeError(e);
    }
  }

  // turn evaluate results (null, Double, String, boolean) in java language to lox language
  private String toString(Object obj) {
    if (obj == null) {
      return "nil";
    }

    if (obj instanceof Double) {
      // lox uses double-precision numbers for intergers too. in that case, we don't print the .0 which java adds 
      String num = obj.toString();
      if (num.endsWith(".0")) {
        return num.substring(0, num.length() - 2);
      }
      return num;
    }

    return obj.toString();
  }

  Object evaluate(Expr expr) {
    return expr.accept(this);
  }

  @Override 
  public Object visitLiteralExpr(Expr.Literal expr) {
    return expr.value;
  }

  @Override 
  public Object visitUnaryExpr(Expr.Unary expr) {
    Object right = evaluate(expr.right);
    switch (expr.operator.type) {
      case MINUS:
        checkOperandIsDouble(expr.operator, right);
        return -(double)right;
      case BANG:
        return !isTrue(right);
      default:
        throw new CompilerInternalError("unexpected operator in unary expression: " + expr.operator.type);
    }
  }

  // in Lox, only nil and false are false-y, other objects are all true-y
  private boolean isTrue(Object obj) {
    if (obj == null || (obj instanceof Boolean && (boolean)obj == false)) {
      return false;
    } else {
      return true;
    }
  } 

  private void checkOperandIsDouble(Token operator, Object operand) {
    if (operand instanceof Double) return;
    else throw new RuntimeError(operator, "Operand must be a number");
  }

  @Override
  public Object visitBinaryExpr(Expr.Binary expr) {
    Object left = evaluate(expr.left);
    Object right = evaluate(expr.right);

    switch (expr.operator.type) {
      case PLUS:
        if (left instanceof String && right instanceof String) {
          return (String)left + (String)right;
        } else if (left instanceof Double && right instanceof Double) {
          return (double)left + (double)right;
        } else {
          throw new RuntimeError(expr.operator, "Operands must be two numbers or two strings.");
        }
      case MINUS:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left - (double)right;
      case STAR:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left * (double)right;
      case SLASH:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left / (double)right;
      case EQUAL_EQUAL:
        return isEqual(left, right);
      case BANG_EQUAL:
        return !isEqual(left, right);
      case LESS:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left < (double)right;
      case LESS_EQUAL:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left <= (double)right;
      case GREATER:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left > (double)right;
      case GREATER_EQUAL:
        checkOperandAreDoubles(expr.operator, left, right);
        return (double)left >= (double)right;
      default:
        throw new CompilerInternalError("unexpected operator in binary expression: " + expr.operator.type);
    }
  }

  private boolean isEqual(Object obj1, Object obj2) {
    if (obj1 == null && obj2 == null) {
      return true;
    }
    if (obj1 == null) {
      return false;
    }
    return obj1.equals(obj2); // java throws error if obj1 is null; returns false if obj2 is null
  }

  private void checkOperandAreDoubles(Token operator, Object operand1, Object operand2) {
    if (operand1 instanceof Double && operand2 instanceof Double) return;
    else throw new RuntimeError(operator, "Operands must be two numbers.");
  }
}