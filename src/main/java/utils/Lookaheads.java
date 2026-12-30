package utils;

import compiler.Lexer.Symbol;

public class Lookaheads {
    // =========================================== Lookaheads ===========================================

    public static int block_la(Symbol currentSymbol) {
        // FIRST set of statement
        if (currentSymbol.equals("TYPE")
                || currentSymbol.equals("KEYWORD", "final")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("KEYWORD", "def")
                || currentSymbol.equals("KEYWORD", "while")
                || currentSymbol.equals("KEYWORD", "for")
                || currentSymbol.equals("KEYWORD", "if")
                || currentSymbol.equals("KEYWORD", "coll")
                || currentSymbol.equals("COLLECTION")
                || currentSymbol.equals("KEYWORD", "return")) {
            return 1; // rule 1: statement block
        }
        // FOLLOW set of block (epsilon)
        if (currentSymbol.equals("BRACKET", "}") || currentSymbol.equals("END")) {
            return 2; // rule 2: epsilon
        }
        throw new RuntimeException("Syntax Error: Invalid token in block.");
    }

    public static int statement_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE") ||
                currentSymbol.equals("KEYWORD", "final")){
            return 3;
        }
        if (currentSymbol.equals("IDENTIFIER")) return 4;
        if (currentSymbol.equals("KEYWORD", "def")) return 5;
        if (currentSymbol.equals("KEYWORD", "while")) return 6;
        if (currentSymbol.equals("KEYWORD", "for")) return 7;
        if (currentSymbol.equals("KEYWORD", "if")) return 8;
        if (currentSymbol.equals("KEYWORD", "coll")
                || currentSymbol.equals("COLLECTION")) return 9;
        if (currentSymbol.equals("KEYWORD", "return")) return 10;

        throw new RuntimeException("Syntax Error: Invalid token in block.");
    }

    public static int declaration_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE") || currentSymbol.equals("KEYWORD", "final")) return 11;
        throw new RuntimeException("Syntax Error: Invalid token in statement.");
    }

    public static int identifierStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("ASSIGN")
                || currentSymbol.equals("BRACKET", "[")
                || currentSymbol.equals("DOT")
                || currentSymbol.equals("SEMICOLON")) return 12;
        if (currentSymbol.equals("BRACKET", "(")) return 13;
        throw new RuntimeException("Syntax Error: Invalid token in identifier statement.");
    }

    public static int functionDefinition_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "def")) return 14;
        throw new RuntimeException("Syntax Error: Invalid token in function definition.");
    }

    public static int whileStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "while")) return 15;
        throw new RuntimeException("Syntax Error: Invalid token in while.");
    }

    public static int forStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "for")) return 16;
        throw new RuntimeException("Syntax Error: Invalid token in for.");
    }

    public static int ifElseStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "if")) return 17;
        throw new RuntimeException("Syntax Error: Invalid token in if else.");
    }

    public static int elseStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "else")) return 18;
        return 19;
    }

    public static int collectionStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "coll")) return 20;
        if (currentSymbol.equals("COLLECTION")) return 21;
        throw new RuntimeException("Syntax Error: Invalid token in collection statement.");
    }

    public static int assignmentStatement_la(Symbol currentSymbol){
        if (currentSymbol.equals("ASSIGN")) return 22;
        if (currentSymbol.equals("BRACKET", "[")) return 23;
        if (currentSymbol.equals("DOT")) return 24;
        if (currentSymbol.equals("SEMICOLON")) return 25;
        throw new RuntimeException("Syntax Error: Invalid token in assignment.");
    }

    public static int finalOption_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "final")) return 26;
        if (currentSymbol.equals("TYPE") ) return 27;
        throw new RuntimeException("Syntax Error: Invalid token in final option.");
    }

    public static int functionType_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE")) return 28;
        if (currentSymbol.equals("COLLECTION")) return 29;
        if (currentSymbol.equals("IDENTIFIER")) return 30;
        throw new RuntimeException("Syntax Error: Invalid token in function type.");
    }

    public static int arrayOption_la(Symbol currentSymbol, Symbol next){
        if (currentSymbol.equals("BRACKET", "[") && next.equals("BRACKET", "]")) return 31;
        if (currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("BRACKET", "[")
                || currentSymbol.equals("KEYWORD", "array")) return 32;
        throw new RuntimeException("Syntax Error: Invalid token in array option.");
    }

    public static int collectionFieldsDeclaration_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE") || currentSymbol.equals("COLLECTION")) return 33;
        if (currentSymbol.equals("BRACKET", "}")) return 34;
        throw new RuntimeException("Syntax Error: Invalid token in collection fields.");
    }

    public static int functionArguments_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE")) return 35;
        if (currentSymbol.equals("IDENTIFIER")) return 36;
        if (currentSymbol.equals("COLLECTION")) return 37;
        if (currentSymbol.equals("BRACKET", ")")) return 38;
        throw new RuntimeException("Syntax Error: Invalid token in function arguments.");
    }

    public static int functionArguments_p_la(Symbol currentSymbol){
        if (currentSymbol.equals("COMA")) return 39;
        if (currentSymbol.equals("BRACKET", "(")) return 40;
        if (currentSymbol.equals("BRACKET", ")")) return 41;
        throw new RuntimeException("Syntax Error: Invalid token in function arguments p.");
    }

    public static int identifierArgumentOption_la(Symbol currentSymbol){
        if (currentSymbol.equals("IDENTIFIER")) return 42;
        if (currentSymbol.equals("BRACKET", "[")) return 43;
        throw new RuntimeException("Syntax Error: Invalid token in identifier arguments.");
    }

    public static int arrayKeywordOption_la(Symbol currentSymbol){
        if (currentSymbol.equals("KEYWORD", "array")) return 44;
        if (currentSymbol.equals("BRACKET", "[")
                || currentSymbol.equals("IDENTIFIER")) return 45;
        throw new RuntimeException("Syntax Error: Invalid token in array keyword option.");
    }

    public static int forConditions_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE")
                || currentSymbol.equals("IDENTIFIER")) return 46;
        throw new RuntimeException("Syntax Error: Invalid token in for conditions.");
    }

    public static int typeOption_la(Symbol currentSymbol){
        if (currentSymbol.equals("TYPE")) return 47;
        if (currentSymbol.equals("IDENTIFIER")) return 48;
        throw new RuntimeException("Syntax Error: Invalid token in type option.");
    }

    public static int returnStatement_la(Symbol currentSymbol) {
        if (currentSymbol.equals("KEYWORD", "return")) return 49;
        return 50;
    }

    public static int returnExpression_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 51;
        return 52;
    }

    public static int logicalExpression_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 53;
        throw new RuntimeException("Syntax Error: Invalid token in logicalExpression.");
    }

    public static int bitwise_la(Symbol currentSymbol){
        if (currentSymbol.equals("AND")) return 54;
        if (currentSymbol.equals("OR")) return 55;
        return 56;
    }

    public static int comparison_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 57;
        throw new RuntimeException("Syntax Error: Invalid token in comparison.");
    }

    public static int comparison_p_la(Symbol currentSymbol){
        if (currentSymbol.equals("COMPARISON")) return 58;
        return 59;
    }

    public static int addSub_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 60;
        throw new RuntimeException("Syntax Error: Invalid token in add / sub.");
    }

    public static int addSub_p_la(Symbol currentSymbol, int currentIndex, int size, Symbol next){
        if (currentSymbol.equals("ADD")) return 61;
        if (currentSymbol.equals("SUBTRACT")) {
            if (currentIndex + 1 < size && next.equals("COMPARISON", ">")) {
                return 63; // Epsilon when we encounter a '->' arrow
            }
            return 62;
        }
        return 63;
    }

    public static int multDivMod_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 64;
        throw new RuntimeException("Syntax Error: Invalid token in mult / div / mod.");
    }

    public static int multDivMod_p_la(Symbol currentSymbol){
        if (currentSymbol.equals("MULTIPLY")) return 65;
        if (currentSymbol.equals("DIVIDE")) return 66;
        if (currentSymbol.equals("MODULO")) return 67;
        return 68;
    }

    public static int unary_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY") )return 69;
        if (currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 70;
        throw new RuntimeException("Syntax Error: Invalid token in unary.");
    }

    public static int postfix_expression_la(Symbol currentSymbol){
        if (currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 71;
        throw new RuntimeException("Syntax Error: Invalid token in postfix.");
    }

    public static int postfix_la(Symbol currentSymbol){
        if (currentSymbol.equals("BRACKET", "[")) return 72;
        if (currentSymbol.equals("DOT")) return 73;
        if (currentSymbol.equals("BRACKET", "(")) return 74;
        return 75;
    }

    public static int functionCallArguments_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 76;
        return 77;
    }

    public static int functionCallArguments_p_la(Symbol currentSymbol){
        if (currentSymbol.equals("COMA")) return 78;
        return 79;
    }

    public static int primary_la(Symbol currentSymbol){
        if (currentSymbol.equals("BRACKET", "(")) return 80;
        if (currentSymbol.equals("IDENTIFIER")) return 81;
        if (currentSymbol.equals("NUMBER")) return 82;
        if (currentSymbol.equals("BOOL")) return 83;
        if (currentSymbol.equals("STRING")) return 84;
        if (currentSymbol.equals("FLOAT")) return 85;
        if (currentSymbol.equals("TYPE")) return 86;
        if (currentSymbol.equals("COLLECTION")) return 87;
        throw new RuntimeException("Syntax Error: Invalid token in primary.");
    }

    public static int collectionArguments_la(Symbol currentSymbol){
        if (currentSymbol.equals("UNARY")
                || currentSymbol.equals("BRACKET", "(")
                || currentSymbol.equals("IDENTIFIER")
                || currentSymbol.equals("NUMBER")
                || currentSymbol.equals("BOOL")
                || currentSymbol.equals("STRING")
                || currentSymbol.equals("FLOAT")
                || currentSymbol.equals("TYPE")
                || currentSymbol.equals("COLLECTION")) return 88;
        return 89;
    }

    public static int collectionArguments_p_la(Symbol currentSymbol){
        if (currentSymbol.equals("COMA")) return 90;
        return 91;
    }
}
