package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class VarDeclarationNode extends ASTNode {
        public String idNode,type;
        public ASTNode valueNode;
        public boolean isFinal, isArray;
        public VarDeclarationNode(boolean isFinal, String type, boolean isArray, String idNode, ASTNode valueNode){this.isFinal = isFinal; this.type = type; this.isArray = isArray; this.idNode = idNode; this.valueNode = valueNode;}

        @Override
        public String nodeName() {
            String finalPart = isFinal ? "final " : "";
            String arrayPart = isArray ? "[]" : "";
            return "VariableDeclaration, " + finalPart + type + arrayPart + " " + idNode;
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (valueNode != null) out.add(valueNode);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
