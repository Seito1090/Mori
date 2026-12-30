package utils.Nodes;

import compiler.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class CollectionDefNode extends ASTNode {
        public String collectionName;
        public List<ASTNode> collectionFields;
        public CollectionDefNode(String collectionName, List<ASTNode> collectionFields){this.collectionName = collectionName; this.collectionFields = collectionFields;}

        @Override
        public String nodeName() {
            return "CollectionDefinition, " + collectionName;
        }

        @Override
        public List<ASTNode> children() {
            return collectionFields == null ? new ArrayList<>() : collectionFields;
        }

        @Override
        public void accept(compiler.Semantics.SemanticAnalyzer visitor) {
            visitor.visit(this);
        }
    }
