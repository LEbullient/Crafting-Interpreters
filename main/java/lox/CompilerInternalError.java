package lox;

public class CompilerInternalError extends RuntimeException{
  CompilerInternalError(String message) {
    super(message);
  }
}
