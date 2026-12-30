package compiler.Lexer;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final List<Symbol> symbols;
    private int currentSymbolIdx = 0;

    public Lexer(Reader input) {
        this.symbols = new ArrayList<>();
        automaton(input);
    }

    /*
    * This function simply returns the next symbol that was lexed, END symbol signifies the end
    * of the lexed input.
    * Note this returns null if an unexpected issue arises
    * */
    public Symbol getNextSymbol() {
        currentSymbolIdx++;
        if (currentSymbolIdx > symbols.size() || symbols.isEmpty()) {
            return null;
        }
        return symbols.get(currentSymbolIdx - 1);
    }

    /*
    * This is the main part of the lexer, the automaton. This follows basically what was covered in class.
    * */
    public void automaton(Reader input) {
        State currentState = State.BASIC;
        boolean isNumber = false;
        StringBuilder buffer = new StringBuilder(); // the string holding the attribute so far
        int charvalue; // the value read
        try {
            while ((charvalue = input.read()) != -1){
                switch (currentState) {
                    case BASIC -> {
                        // Order of checks
                        if (charvalue == 35){
                            currentState = State.COMMENT;
                        } else if (isNumber(charvalue)) {
                            // we are on a number
                            buffer.append((char) charvalue);
                            currentState = State.NUMBER;
                        } else if (charvalue == 38) {
                            currentState = State.AND;
                        } else if (charvalue == 60){
                            currentState = State.LE;
                        } else if (charvalue == 61) {
                            currentState = State.ASSIGN;
                        } else if (charvalue == 62){
                            currentState = State.GE;
                        } else if (charvalue == 124) {
                            currentState = State.OR;
                        } else if (isPotentialType(charvalue)){
                            buffer.append((char) charvalue);
                            currentState = State.TYPE;
                        } else if (isPotentialKeyword(charvalue)){
                            buffer.append((char) charvalue);
                            currentState = State.KEYWORD;
                        } else if (isLowLetter(charvalue) || charvalue == 95){
                            buffer.append((char) charvalue);
                            currentState = State.IDENTIFIER;
                        } else if (charvalue == 34){
                            currentState = State.STRING;
                        } else if (isUpperLetter(charvalue)){
                            buffer.append((char) charvalue);
                            currentState = State.CLASS;
                        } else {
                            Symbol sym = checkSymbol(charvalue, 1);
                            if (sym != null){this.symbols.add(sym);}
                        }
                    }
                    case COMMENT -> {
                        if (charvalue == '\n'){currentState = State.BASIC;}
                    }
                    case NUMBER -> {
                        Symbol sym;
                        if (isNumber(charvalue)) {
                            // we are still on a number
                            buffer.append((char) charvalue);
                        } else if (charvalue == 46){
                            buffer.append((char) charvalue);
                            isNumber = true;
                            currentState = State.DOT;
                        } else if (charvalue == 61) {
                            sym = new Symbol("NUMBER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.ASSIGN;
                        } else if (charvalue == 60){
                            sym = new Symbol("NUMBER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.LE;
                        } else if (charvalue == 62){
                            sym = new Symbol("NUMBER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.GE;
                        } else if (charvalue == 32){
                            sym = new Symbol("NUMBER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (charvalue == 59){
                            sym = new Symbol("NUMBER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            sym = new Symbol("SEMICOLON", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else {
                            if ((sym = checkSymbol(charvalue, 0)) != null){
                                Symbol num = new Symbol("NUMBER", buffer.toString());
                                this.symbols.add(num);
                                this.symbols.add(sym);
                                buffer = new StringBuilder();
                                currentState = State.BASIC;
                            } else {
                                currentState = State.ERROR;
                            }
                        }
                    }
                    case DOT -> {
                        if (isNumber(charvalue) && isNumber) {
                            // we are on a float
                            buffer.append((char) charvalue);
                            currentState = State.FLOAT;
                            isNumber = false;
                        } else if ((isLowLetter(charvalue) || charvalue == 95) && !isNumber) {
                            Symbol sym = new Symbol("DOT", "");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            buffer.append((char) charvalue);
                            currentState = State.IDENTIFIER;
                        } else {
                            currentState = State.ERROR;
                        }
                    }
                    case FLOAT -> {
                        Symbol sym;
                        if (isNumber(charvalue)) {
                            // we are still on a float
                            buffer.append((char) charvalue);
                        } else if (charvalue == 61) {
                            sym = new Symbol("FLOAT", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.ASSIGN;
                        } else if (charvalue == 60){
                            sym = new Symbol("FLOAT", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.LE;
                        } else if (charvalue == 62){
                            sym = new Symbol("FLOAT", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.GE;
                        } else if (charvalue == 32){
                            sym = new Symbol("FLOAT", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (charvalue == 59){
                            sym = new Symbol("FLOAT", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            sym = new Symbol("SEMICOLON", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else {
                            // error
                            if ((sym = checkSymbol(charvalue, 0)) != null){
                                Symbol num = new Symbol("FLOAT", buffer.toString());
                                this.symbols.add(num);
                                this.symbols.add(sym);
                                buffer = new StringBuilder();
                                currentState = State.BASIC;
                            } else {
                                currentState = State.ERROR;
                            }
                        }
                    }
                    case LE -> {
                        Symbol sym;
                        if (charvalue == 61){
                            sym = new Symbol("COMPARISON", "<=");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (charvalue == 32) {
                            sym = new Symbol("COMPARISON", "<");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (isNumber(charvalue)) {
                            sym = new Symbol("COMPARISON", "<");
                            this.symbols.add(sym);
                            currentState = State.NUMBER;
                        } else if (isLowLetter(charvalue)) {
                            sym = new Symbol("COMPARISON", "<");
                            this.symbols.add(sym);
                            currentState = State.IDENTIFIER;
                        } else {
                            currentState = State.ERROR;
                        }
                    }
                    case GE -> {
                        Symbol sym;
                        if (charvalue == 61){
                            sym = new Symbol("COMPARISON", ">=");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (charvalue == 32) {
                            sym = new Symbol("COMPARISON", ">");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (isNumber(charvalue)) {
                            sym = new Symbol("COMPARISON", ">");
                            this.symbols.add(sym);
                            currentState = State.NUMBER;
                        } else if (isLowLetter(charvalue)) {
                            sym = new Symbol("COMPARISON", ">");
                            this.symbols.add(sym);
                            currentState = State.IDENTIFIER;
                        } else {
                            currentState = State.ERROR;
                        }
                    }
                    case ASSIGN -> {
                        if (charvalue == 61) {
                            Symbol sym = new Symbol("COMPARISON", "==");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (charvalue == 47) {
                            currentState = State.DIFF;
                        } else if (charvalue == 32){
                            Symbol sym = new Symbol("ASSIGN", "");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (charvalue == 34){
                            Symbol sym = new Symbol("ASSIGN", "");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.STRING;
                        } else {
                            Symbol sym = new Symbol("ASSIGN", "");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            buffer.append((char) charvalue);
                            if (isNumber(charvalue)){ currentState = State.NUMBER;}
                            else if (isLowLetter(charvalue) || charvalue == 95){currentState = State.IDENTIFIER;}
                            else {currentState = State.ERROR;}
                        }
                    }
                    case STRING -> {
                        if (charvalue == 34){
                            Symbol sym = new Symbol("STRING", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else {
                            buffer.append((char) charvalue);
                        }
                    }
                    case DIFF -> {
                        if (charvalue == 61){
                            Symbol sym = new Symbol("COMPARISON", "=/=");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else {
                            currentState = State.ERROR;
                        }
                    }
                    case OR -> {
                        if (charvalue == 124) {
                            Symbol sym = new Symbol("OR", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else {
                            currentState = State.ERROR;
                        }
                    }
                    case AND -> {
                        if (charvalue == 38) {
                            Symbol sym = new Symbol("AND", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else {
                            currentState = State.ERROR;
                        }
                    }
                    case TYPE -> {
                        buffer.append((char) charvalue);
                        if (buffer.length() > "STRING".length()) {
                            currentState = State.ERROR;
                        } else if (buffer.toString().equals("INT")){
                            Symbol sym = new Symbol("TYPE", "int");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("BOOL")){
                            Symbol sym = new Symbol("TYPE", "bool");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("FLOAT")){
                            Symbol sym = new Symbol("TYPE", "float");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("ARRAY")){
                            Symbol sym = new Symbol("KEYWORD", "array");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("STRING")){
                            Symbol sym = new Symbol("TYPE", "string");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        }
                    }
                    case KEYWORD -> {
                        Symbol sym;
                        if (buffer.length() > "return".length()) {
                            if (charvalue == 32) {
                                sym = new Symbol("IDENTIFIER", buffer.toString());
                                this.symbols.add(sym);
                                buffer = new StringBuilder();
                                currentState = State.BASIC;
                            } else {
                                buffer.append((char) charvalue);
                                currentState = State.IDENTIFIER;
                            }
                        } else if (buffer.toString().equals("if")){
                            sym = new Symbol("KEYWORD", "if");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("def")){
                            sym = new Symbol("KEYWORD", "def");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("for")){
                            sym = new Symbol("KEYWORD", "for");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("while")){
                            sym = new Symbol("KEYWORD", "while");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("not")){
                            sym = new Symbol("UNARY", "not");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("else")){
                            sym = new Symbol("KEYWORD", "else");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("coll")){
                            sym = new Symbol("KEYWORD", "coll");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("final")){
                            sym = new Symbol("KEYWORD", "final");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("true")){
                            Symbol sym1 = new Symbol("BOOL", "true");
                            this.symbols.add(sym1);
                            if ((sym = checkSymbol(charvalue, 1)) != null) this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("false")){
                            Symbol sym1 = new Symbol("BOOL", "false");
                            this.symbols.add(sym1);
                            if ((sym = checkSymbol(charvalue, 1)) != null) this.symbols.add(sym);
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (buffer.toString().equals("return")){
                            sym = new Symbol("KEYWORD", "return");
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (charvalue == 59){
                            sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            sym = new Symbol("SEMICOLON", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (charvalue == 61){
                            sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.ASSIGN;
                        } else if (charvalue == 46){
                            sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.DOT;
                        } else if (charvalue == 32) {
                            sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (isBracket(charvalue)) {
                            sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            buffer.append((char) charvalue);
                            sym = new Symbol("BRACKET", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if ((sym = checkSymbol(charvalue, 1)) != null){
                            Symbol sym1 = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym1);
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else {
                            buffer.append((char) charvalue);
                        }

                    }
                    case IDENTIFIER -> {
                        Symbol sym1;
                        if (charvalue == 61){
                            Symbol sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.ASSIGN;
                        } else if (charvalue == 32){
                            Symbol sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (isNumber(charvalue) || charvalue == 95 || isLowLetter(charvalue) || (charvalue <= 90 && charvalue >= 65))  {
                            buffer.append((char) charvalue);
                        } else if (charvalue == 59){
                            Symbol sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            sym = new Symbol("SEMICOLON", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (charvalue == 46){
                            Symbol sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.DOT;
                        } else if ((sym1 = checkSymbol(charvalue, 1)) != null) {
                            Symbol sym = new Symbol("IDENTIFIER", buffer.toString());
                            this.symbols.add(sym);
                            this.symbols.add(sym1);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else {
                            buffer.append((char) charvalue);
                        }
                    }
                    case CLASS -> {
                        Symbol sym1;
                        if (charvalue == 61){
                            Symbol sym = new Symbol("COLLECTION", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.ASSIGN;
                        } else if (charvalue == 32){
                            Symbol sym = new Symbol("COLLECTION", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else if (isNumber(charvalue) || charvalue == 95 || isLowLetter(charvalue) || isUpperLetter(charvalue))  {
                            buffer.append((char) charvalue);
                        } else if (charvalue == 59){
                            Symbol sym = new Symbol("COLLECTION", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            sym = new Symbol("SEMICOLON", "");
                            this.symbols.add(sym);
                            currentState = State.BASIC;
                        } else if (charvalue == 46){
                            Symbol sym = new Symbol("COLLECTION", buffer.toString());
                            this.symbols.add(sym);
                            buffer = new StringBuilder();
                            currentState = State.DOT;
                        } else if ((sym1 = checkSymbol(charvalue, 1)) != null) {
                            Symbol sym = new Symbol("COLLECTION", buffer.toString());
                            this.symbols.add(sym);
                            this.symbols.add(sym1);
                            buffer = new StringBuilder();
                            currentState = State.BASIC;
                        } else {
                            buffer.append((char) charvalue);
                        }
                    }
                    case ERROR -> throw new RuntimeException();
                }
            }

            normalizeUnaryOperators();

            Symbol sym = new Symbol("END", "");
            this.symbols.add(sym);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //=========================== Helper functions ===========================
    /*
     * This function is used to determine if a symbol is an operator or another special character
     * our language should support
     * */
    private Symbol checkSymbol(int charvalue, int type){
        Symbol sym = null;
        switch (charvalue){
            case 37 -> sym = new Symbol("MODULO", "");
            case 41 -> sym = new Symbol("BRACKET", ")");
            case 42 -> sym = new Symbol("MULTIPLY", "");
            case 43 -> sym = new Symbol("ADD", "");
            case 44 -> sym = new Symbol("COMA", "");
            case 45 -> sym = new Symbol("SUBTRACT", "");
            case 47 -> sym = new Symbol("DIVIDE", "");
            case 93 -> sym = new Symbol("BRACKET", "]");
            case 125 -> sym = new Symbol("BRACKET", "}");
        }

        if ((type == 1) && (sym == null)){
            switch (charvalue){
                case 40 -> sym = new Symbol("BRACKET", "(");
                case 46 -> sym = new Symbol("DOT", "");
                case 59 -> sym = new Symbol("SEMICOLON", "");
                case 91 -> sym = new Symbol("BRACKET", "[");
                case 123 -> sym = new Symbol("BRACKET", "{");
            }
        }

        return sym;
    }

    private boolean isNumber(int charvalue){
        return charvalue >= 48 && charvalue <= 57;
    }

    private boolean isLowLetter(int charvalue){
        return charvalue >= 97 && charvalue <= 122;
    }

    private boolean isPotentialType(int charvalue){
        return charvalue == 65 || charvalue == 66 || charvalue == 70 || charvalue == 73 || charvalue == 83;
    }

    private boolean isPotentialKeyword(int charvalue){
        return charvalue == 116 || charvalue == 110 || charvalue == 114 || charvalue == 101 || charvalue == 102 || charvalue == 105 || charvalue == 99 || charvalue == 119 || charvalue == 100;
    }

    private boolean isBracket(int charvalue){
        return charvalue == 40 || charvalue == 41 || charvalue == 91 || charvalue == 93 || charvalue == 123 || charvalue == 125;
    }

    private boolean isUpperLetter(int charvalue){
        return charvalue >= 65 && charvalue <= 90;
    }

    private void normalizeUnaryOperators() {
        for (int i = 0; i < this.symbols.size(); i++) {
            Symbol current = this.symbols.get(i);

            if (!current.equals("SUBTRACT")) {
                continue;
            }

            Symbol previous = previousSymbol(i - 1);
            Symbol next = nextSymbol(i + 1);

            if (isUnaryPrefixPosition(previous) && canStartUnaryOperand(next)) {
                this.symbols.set(i, new Symbol("UNARY", "-"));
            }
        }
    }

    private Symbol previousSymbol(int index) {
        if (index < 0 || index >= this.symbols.size()) {
            return null;
        }
        return this.symbols.get(index);
    }

    private Symbol nextSymbol(int index) {
        if (index < 0 || index >= this.symbols.size()) {
            return null;
        }
        return this.symbols.get(index);
    }

    private boolean isUnaryPrefixPosition(Symbol previous) {
        if (previous == null) {
            return true;
        }

        if (previous.equals("ASSIGN")
                || previous.equals("COMA")
                || previous.equals("ADD")
                || previous.equals("SUBTRACT")
                || previous.equals("MULTIPLY")
                || previous.equals("DIVIDE")
                || previous.equals("MODULO")
                || previous.equals("AND")
                || previous.equals("OR")
                || previous.equals("COMPARISON")
                || previous.equals("UNARY")
                || previous.equals("KEYWORD", "return")) {
            return true;
        }

        return previous.equals("BRACKET", "(") || previous.equals("BRACKET", "[");
    }

    private boolean canStartUnaryOperand(Symbol next) {
        if (next == null) {
            return false;
        }

        return next.equals("NUMBER")
                || next.equals("FLOAT")
                || next.equals("IDENTIFIER")
                || next.equals("COLLECTION")
                || next.equals("BOOL")
                || next.equals("STRING")
                || next.equals("TYPE")
                || next.equals("UNARY")
                || next.equals("BRACKET", "(");
    }


}
