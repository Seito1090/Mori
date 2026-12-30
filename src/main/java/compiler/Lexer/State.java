package compiler.Lexer;

public enum State {
    BASIC,
    TYPE,
    NUMBER,
    FLOAT,
    DOT,
    IDENTIFIER,
    STRING,
    CLASS,
    ASSIGN,
    DIFF,
    KEYWORD,
    LE,
    GE,
    OR,
    AND,
    COMMENT,
    ERROR
}
