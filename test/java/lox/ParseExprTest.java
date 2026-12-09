package lox;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParseExprTest {
  private String ast (String input) {
    Expr expr = new Parser(new Scanner(input).scanTokens()).parse();
    return new AstPrinter().print(expr);
  }

  @Test
  void factorHigherThanTerm() {
    assertEquals("(+ 1.0 (* 2.0 3.0))", ast("1 + 2 * 3"));
  }

  @Test
  void parenHigherThanFactor() {
    assertEquals("(* (+ 1.0 2.0) 3.0)", ast("(1 + 2) * 3"));
  }

  @Test
  void leftAssociative() {
    assertEquals("(+ (+ 1.0 2.0) 3.0)", ast("1 + 2 + 3"));
    assertEquals("(+ (+ str1 str2) str3)", ast("\"str1\" + \"str2\" + \"str3\""));
  }

  @Test
  void unaryHigherThanFactor() {
    assertEquals("(* 1.0 (- 2.0))", ast("1 * -2"));
  }
}
