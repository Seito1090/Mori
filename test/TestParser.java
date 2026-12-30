import static org.junit.Assert.*;

import compiler.ASTNode;
import utils.Nodes.BlockNode;
import compiler.Lexer.Lexer;
import compiler.Lexer.Symbol;
import compiler.Parser.Parser;
import utils.Nodes.ProgramNode;
import org.junit.Test;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class TestParser {
    
    private Parser getParser(String input) {
        StringReader reader = new StringReader(input);
        Lexer lexer = new Lexer(reader);
        Symbol sym;
        List<Symbol> symbols = new ArrayList<>();
        while ((sym = lexer.getNextSymbol()) != null){
            symbols.add(sym);
        }
        return new Parser(symbols);
    }

    private String parseAst(String input) {
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        assertNotNull(program);
        return parser.getAST(program);
    }
    
    @Test
    public void testSpaces(){
        String input = "INT x = 2 ;";
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        assertNotNull(program);
        assertTrue(program instanceof ProgramNode);

        ProgramNode root = (ProgramNode) program;
        assertTrue(root.root instanceof BlockNode);

        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testMotherOfTests() {
        String input = "INT i = 3 ; final FLOAT j = 3.2 * 5.0 ; final INT k = i * 3 ; final STRING message = \"Hello\" ; final BOOL isEmpty = true ; coll Point { INT x ; INT y ; } coll Person { STRING name ; Point location ; INT [ ] history ; } INT a = 3 ; INT [ ] c = INT ARRAY [ 5 ] ; Person d = Person ( \"me\" , Point ( 3 , 7 ) , INT ARRAY [ i * 2 ] ) ; def INT square ( INT v ) { return v * v ; } def Point copyPoints ( Point [ ] p ) { return Point ( p [ 0 ] . x + p [ 1 ] . x , p [ 0 ] . y + p [ 1 ] . y ) ; } def main ( ) { INT value = read_INT ( ) ; println ( square ( value ) ) ; INT i ; for ( i ; 1 - > 100 ; i + 1 ) { while ( value =/= 3 ) { if ( i > 10 ) { value = value - 1 ; } else { write ( message ) ; } } } i = ( i + 2 ) * 2 ; }";
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
        assertNotNull(program);
    }

    @Test
    public void testSimpleDeclarationAstPrint() {
        String input = "INT x = 1 + 2 ;";
        String ast = parseAst(input);

        assertTrue(ast.contains("Program"));
        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("AssignmentOperator"));
        assertTrue(ast.contains("ArithmeticOperator, +"));
        assertTrue(ast.contains("Integer, 1"));
        assertTrue(ast.contains("Integer, 2"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testOperatorPrecedenceAst() {
        String input = "INT x = 1 + 2 * 3 ;";
        String ast = parseAst(input);

        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("ArithmeticOperator, +"));
        assertTrue(ast.contains("ArithmeticOperator, *"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testIfElseAndWhileAst() {
        String input = "def main ( ) { INT x = 0 ; while ( x < 5 ) { if ( x > 2 ) { x = x + 1 ; } else { x = x + 2 ; } } }";
        String ast = parseAst(input);

        assertTrue(ast.contains("FunctionDefinition, void main"));
        assertTrue(ast.contains("While"));
        assertTrue(ast.contains("If"));
        assertTrue(ast.contains("ComparisonOperator, <"));
        assertTrue(ast.contains("ComparisonOperator, >"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testForTypedInitAst() {
        String input = "def main ( ) { for ( INT i ; 1 - > 10 ; i + 1 ) { } }";
        String ast = parseAst(input);

        assertTrue(ast.contains("For"));
        assertTrue(ast.contains("VariableDeclaration, int i"));
        assertTrue(ast.contains("Integer, 1"));
        assertTrue(ast.contains("Integer, 10"));
        assertTrue(ast.contains("ArithmeticOperator, +"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testFunctionCallsAndCollectionCreationAst() {
        String input = "coll Point { INT x ; INT y ; } Point p = Point ( 1 , 2 ) ; print ( p ) ;";
        String ast = parseAst(input);

        assertTrue(ast.contains("CollectionDefinition, Point"));
        assertTrue(ast.contains("VariableDeclaration, Point p"));
        assertTrue(ast.contains("CollectionDefinition, Point"));
        assertTrue(ast.contains("FunctionCall, print"));
        assertTrue(ast.contains("Identifier, p"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testParenthesesPrecedenceAst() {
        String ast = parseAst("INT x = ( 2 + 1 ) * 3 ;");

        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("ArithmeticOperator, *"));
        assertTrue(ast.contains("ArithmeticOperator, +"));
    }

    @Test
    public void testBooleanPrecedenceAst() {
        String ast = parseAst("BOOL ok = a < b && c < d || e < f ;");

        assertTrue(ast.contains("VariableDeclaration, bool ok"));
        assertTrue(ast.contains("LogicalOperator, &&"));
        assertTrue(ast.contains("LogicalOperator, ||"));
        assertTrue(ast.contains("ComparisonOperator, <"));
    }

    @Test
    public void testReturnWithoutExpressionAst() {
        String ast = parseAst("def main ( ) { return ; }");

        assertTrue(ast.contains("FunctionDefinition, void main"));
        assertTrue(ast.contains("Return"));
    }

    @Test
    public void testIfWithoutElseAst() {
        String ast = parseAst("def main ( ) { if ( x > 0 ) { x = 1 ; } }");

        assertTrue(ast.contains("If"));
        assertTrue(ast.contains("ComparisonOperator, >"));
        assertFalse(ast.contains("else"));
    }

    @Test
    public void testForWithoutTypeAst() {
        String ast = parseAst("def main ( ) { for ( i ; 0 - > 10 ; i + 1 ) { } }");

        assertTrue(ast.contains("For"));
        assertTrue(ast.contains("Identifier, i"));
        assertTrue(ast.contains("Integer, 0"));
        assertTrue(ast.contains("Integer, 10"));
    }

    @Test
    public void testArrayDeclarationAndCreationAst() {
        String ast = parseAst("INT [ ] a = INT ARRAY [ 4 ] ;");

        assertTrue(ast.contains("VariableDeclaration, int[] a"));
        assertTrue(ast.contains("ArrayCreation, int"));
        assertTrue(ast.contains("Integer, 4"));
    }

    @Test
    public void testCollectionFieldsWithCollectionTypeAst() {
        String ast = parseAst("coll Point { INT x ; } coll Group { INT x ; Point y ; INT [ ] z ; }");

        assertTrue(ast.contains("CollectionDefinition, Group"));
        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("VariableDeclaration, Point y"));
        assertTrue(ast.contains("VariableDeclaration, int[] z"));
    }

    @Test
    public void testFunctionArgumentShapesAst() {
        String ast = parseAst("def f ( INT x , INT [ ] y , Point p ) { }");

        assertTrue(ast.contains("FunctionDefinition, void f"));
        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("VariableDeclaration, int[] y"));
        assertTrue(ast.contains("VariableDeclaration, Point p"));
    }

    @Test
    public void testNestedFunctionCallsAst() {
        String ast = parseAst("print ( sum ( 1 , mul ( 2 , 3 ) ) ) ;");

        assertTrue(ast.contains("FunctionCall, print"));
        assertTrue(ast.contains("FunctionCall, sum"));
        assertTrue(ast.contains("FunctionCall, mul"));
        assertTrue(ast.contains("Integer, 3"));
    }

    @Test
    public void testMissingSemicolonThrows() {
        assertThrows(RuntimeException.class, () -> parseAst("INT x = 1"));
    }

    @Test
    public void testMalformedForArrowThrows() {
        assertThrows(RuntimeException.class, () -> parseAst("def main ( ) { for ( i ; 1 > 10 ; i + 1 ) { } }"));
    }

    @Test
    public void testUnaryMinusAst() {
        String input = "INT x = - 3 ;";
        String ast = parseAst(input);

        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("UnaryOperator"));
        assertTrue(ast.contains("Integer, 3"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }

    @Test
    public void testtwoid() {
        String input = "INT x = a + b ;";
        String ast = parseAst(input);

        assertTrue(ast.contains("Program"));
        assertTrue(ast.contains("VariableDeclaration, int x"));
        assertTrue(ast.contains("AssignmentOperator"));
        assertTrue(ast.contains("ArithmeticOperator, +"));
        assertTrue(ast.contains("Identifier, a"));
        assertTrue(ast.contains("Identifier, b"));
        Parser parser = getParser(input);
        ASTNode program = parser.parseProgram();
        System.out.println("------------------");
        System.out.print(parser.getAST(program));
        System.out.println("------------------");
    }
}
