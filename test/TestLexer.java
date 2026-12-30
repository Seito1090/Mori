import compiler.Lexer.Symbol;
import org.junit.Test;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import compiler.Lexer.Lexer;

import static org.junit.Assert.*;

public class TestLexer {

    @Test
    public void testSpaces(){
        String input = "INT x = 2 ;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("NUMBER", "2"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testNoSpaces(){
        String input = "INT x=2;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("NUMBER", "2"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testFloat(){
        String input = "INT x=0.2;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("FLOAT", "0.2"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testFLOAT(){
        String input = "FLOAT x=0.2;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "float"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("FLOAT", "0.2"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test0(){
        String input = "final INT i = 3;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "final"));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "i"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("NUMBER", "3"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test1(){
        String input = "final FLOAT j = 3.2*5.0;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "final"));
        correct.add(new Symbol("TYPE", "float"));
        correct.add(new Symbol("IDENTIFIER", "j"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("FLOAT", "3.2"));
        correct.add(new Symbol("MULTIPLY", ""));
        correct.add(new Symbol("FLOAT", "5.0"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test2(){
        String input = "final INT k = i*3;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "final"));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "k"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("IDENTIFIER", "i"));
        correct.add(new Symbol("MULTIPLY", ""));
        correct.add(new Symbol("NUMBER", "3"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test3(){
        String input = "final STRING message = \"Hello\";";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "final"));
        correct.add(new Symbol("TYPE", "string"));
        correct.add(new Symbol("IDENTIFIER", "message"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("STRING", "Hello"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test4(){
        String input = "final BOOL isEmpty  = true;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "final"));
        correct.add(new Symbol("TYPE", "bool"));
        correct.add(new Symbol("IDENTIFIER", "isEmpty"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("BOOL", "true"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test5(){
        String input = "#a[3] = 1234;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test6(){
        String input = "coll Point {\n" +
                "INT x;\n" +
                "INT y;\n" +
                "}";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "coll"));
        correct.add(new Symbol("COLLECTION", "Point"));
        correct.add(new Symbol("BRACKET", "{"));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "y"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("BRACKET", "}"));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test7(){
        String input = "coll Person {\n" +
                "       STRING name;\n" +
                " Point location;\n" +
                " INT[] history;\n" +
                "    }";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "coll"));
        correct.add(new Symbol("COLLECTION", "Person"));
        correct.add(new Symbol("BRACKET", "{"));
        correct.add(new Symbol("TYPE", "string"));
        correct.add(new Symbol("IDENTIFIER", "name"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("COLLECTION", "Point"));
        correct.add(new Symbol("IDENTIFIER", "location"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("IDENTIFIER", "history"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("BRACKET", "}"));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test8(){
        String input = "a.x = 123;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("IDENTIFIER", "a"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("NUMBER", "123"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test9(){
        String input = "a[3].x = 12;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("IDENTIFIER", "a"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("NUMBER", "3"));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("NUMBER", "12"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test10(){
        String input = "#a[3] = 1234;\nINT a = 2;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "a"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("NUMBER", "2"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test11(){
        String input = "def INT square(INT v) {\n" +
                "       return v*v;\n" +
                "   }";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "def"));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "square"));
        correct.add(new Symbol("BRACKET", "("));
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "v"));
        correct.add(new Symbol("BRACKET", ")"));
        correct.add(new Symbol("BRACKET", "{"));
        correct.add(new Symbol("KEYWORD", "return"));
        correct.add(new Symbol("IDENTIFIER", "v"));
        correct.add(new Symbol("MULTIPLY", ""));
        correct.add(new Symbol("IDENTIFIER", "v"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("BRACKET", "}"));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void test12(){
        String input = "def Point copyPoints(Point[] p) {\n" +
                "      return Point(p[0].x+p[1].x, p[0].y+p[1].y);\n" +
                "    }";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("KEYWORD", "def"));
        correct.add(new Symbol("COLLECTION", "Point"));
        correct.add(new Symbol("IDENTIFIER", "copyPoints"));
        correct.add(new Symbol("BRACKET", "("));
        correct.add(new Symbol("COLLECTION", "Point"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("IDENTIFIER", "p"));
        correct.add(new Symbol("BRACKET", ")"));
        correct.add(new Symbol("BRACKET", "{"));
        correct.add(new Symbol("KEYWORD", "return"));
        correct.add(new Symbol("COLLECTION", "Point"));
        correct.add(new Symbol("BRACKET", "("));
        correct.add(new Symbol("IDENTIFIER", "p"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("NUMBER", "0"));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ADD", ""));
        correct.add(new Symbol("IDENTIFIER", "p"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("NUMBER", "1"));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("COMA", ""));
        correct.add(new Symbol("IDENTIFIER", "p"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("NUMBER", "0"));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("IDENTIFIER", "y"));
        correct.add(new Symbol("ADD", ""));
        correct.add(new Symbol("IDENTIFIER", "p"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("NUMBER", "1"));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("IDENTIFIER", "y"));
        correct.add(new Symbol("BRACKET", ")"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("BRACKET", "}"));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testOperators(){
        String input = "= + - * / % == =/= < > <= >= ( ) { } [ ] . && || ; , ";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("ADD", ""));
        correct.add(new Symbol("SUBTRACT", ""));
        correct.add(new Symbol("MULTIPLY", ""));
        correct.add(new Symbol("DIVIDE", ""));
        correct.add(new Symbol("MODULO", ""));
        correct.add(new Symbol("COMPARISON", "=="));
        correct.add(new Symbol("COMPARISON", "=/="));
        correct.add(new Symbol("COMPARISON", "<"));
        correct.add(new Symbol("COMPARISON", ">"));
        correct.add(new Symbol("COMPARISON", "<="));
        correct.add(new Symbol("COMPARISON", ">="));
        correct.add(new Symbol("BRACKET", "("));
        correct.add(new Symbol("BRACKET", ")"));
        correct.add(new Symbol("BRACKET", "{"));
        correct.add(new Symbol("BRACKET", "}"));
        correct.add(new Symbol("BRACKET", "["));
        correct.add(new Symbol("BRACKET", "]"));
        correct.add(new Symbol("DOT", ""));
        correct.add(new Symbol("AND", ""));
        correct.add(new Symbol("OR", ""));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("COMA", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testEmpty(){
        String input = "";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("END", ""));
        Symbol toCheck = lexer.getNextSymbol();
        assertEquals(correct.getFirst().getToken(), toCheck.getToken());
        assertEquals(correct.getFirst().getAttribute(), toCheck.getAttribute());
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testUnaryMinusToken(){
        String input = "INT x = -3;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "int"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("UNARY", "-"));
        correct.add(new Symbol("NUMBER", "3"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }

    @Test
    public void testUnaryNotToken(){
        String input = "BOOL x = not true;";
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        List<Symbol> correct = new ArrayList<>();
        correct.add(new Symbol("TYPE", "bool"));
        correct.add(new Symbol("IDENTIFIER", "x"));
        correct.add(new Symbol("ASSIGN", ""));
        correct.add(new Symbol("UNARY", "not"));
        correct.add(new Symbol("BOOL", "true"));
        correct.add(new Symbol("SEMICOLON", ""));
        correct.add(new Symbol("END", ""));
        for (int x = 0; x < correct.size(); x++){
            Symbol toCheck = lexer.getNextSymbol();
            assertEquals(correct.get(x).getToken(), toCheck.getToken());
            assertEquals(correct.get(x).getAttribute(), toCheck.getAttribute());
        }
        assertNull(lexer.getNextSymbol());
    }
}
