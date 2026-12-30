package utils.Nodes;

import compiler.ASTNode;

public class StringNode extends ASTNode {
        public String value;
        public StringNode(String value) {this.value = value;}

        @Override
        public String nodeName() {
            return "String, " + value;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
