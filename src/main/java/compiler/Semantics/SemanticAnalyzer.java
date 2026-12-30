package compiler.Semantics;

import compiler.ASTNode;
import utils.Nodes.*;

public interface SemanticAnalyzer {
    void visit(ProgramNode node);
    void visit(BlockNode node);
    void visit(VarDeclarationNode node);
    void visit(AssignmentNode node);
    void visit(IdentifierNode node);
    void visit(NumberNode node);
    void visit(FloatNode node);
    void visit(StringNode node);
    void visit(BoolNode node);
    void visit(OperationNode node);
    void visit(UnaryNode node);
    void visit(FunctionDefNode node);
    void visit(FunctionCallNode node);
    void visit(ReturnNode node);
    void visit(IfNode node);
    void visit(WhileNode node);
    void visit(ForNode node);
    void visit(ArrayCreateNode node);
    void visit(ArrayAccessNode node);
    void visit(FieldAccessNode node);
    void visit(CollectionDefNode node);
    void visit(CollectionCreationNode node);

    // idk abt the abstract one ?
    void visit(ASTNode node);
}
