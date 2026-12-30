package utils.Nodes;

import compiler.ASTNode;

public class IdentifierNode extends ASTNode {
        public String value;
        public IdentifierNode(String value) {this.value = value;}

        @Override
        public String nodeName() {
            return "Identifier, " + value;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
