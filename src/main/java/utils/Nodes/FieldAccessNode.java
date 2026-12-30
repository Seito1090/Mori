package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class FieldAccessNode extends ASTNode {
        public ASTNode objectId;
        public String fields;
        public FieldAccessNode(ASTNode objectId, String fields){this.objectId = objectId; this.fields = fields;}

        @Override
        public String nodeName() {
            return "FieldAccess, " + fields;
        }

        @Override
        public List<ASTNode> children() {
            List<ASTNode> out = new ArrayList<>();
            if (objectId != null) out.add(objectId);
            return out;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
