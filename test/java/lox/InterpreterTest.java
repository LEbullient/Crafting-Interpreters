package lox;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InterpreterTest {

  private Object eval(String input) {
    Expr expr = new Parser(new Scanner(input).scanTokens()).parse();
    return new Interpreter().evaluate(expr);
  }
  
  @Test
  void onlyNilAndFalseAreFalsey() {
    assertEquals(true, eval("!nil"));
    assertEquals(true, eval("!false"));
    assertEquals(false, eval("!\"str\""));
    assertEquals(false, eval("!0"));
  }

  @Test
  void equalEqual() {
    assertEquals(true, eval("1 == 1"));
    assertEquals(false, eval("1 == \"1\""));
    assertEquals(false, eval("nil != nil"));
  }

  @Test
  void concatenateStrings() {
    assertEquals("str1str2", eval("\"str1\" + \"str2\""));
  }

  @Test
  void runtimeError() {
    assertThrows(RuntimeError.class, () -> eval("\"str1\" + 2"));
    assertThrows(RuntimeError.class, () -> eval("-true"));
  }
}

/*
Note. on what test cases to include in InterpreterTest/ParserTest:
ParserTest checks the AST tree and precedence; InterpreterTest only checks what each node does
Look at what's in Interpreter.java and test those code
*/