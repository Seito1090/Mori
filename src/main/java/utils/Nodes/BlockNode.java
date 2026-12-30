package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class BlockNode extends ASTNode {
        public List<ASTNode> statements;
        public BlockNode(List<ASTNode> statements){this.statements = statements;}

        @Override
        public String nodeName() {
            return "Block";
        }

        @Override
        public List<ASTNode> children() {
            return statements == null ? new ArrayList<>() : statements;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
