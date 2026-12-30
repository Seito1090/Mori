package compiler.Generator;

import compiler.ASTNode;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import utils.Nodes.*;

public class CodeGenerator implements Opcodes {

    private final ClassWriter cw;
    private final MethodVisitor mv;

    public CodeGenerator(ASTNode rootNode){
        // Code generator takes an AST and produces code targeted to a JVM
        this.cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);

        // Define a minimal class and a static method "main"
        cw.visit(V1_8, ACC_PUBLIC, "Complier", null, "java/lang/Object", null);
        this.mv = cw.visitMethod(ACC_PUBLIC | ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
        mv.visitCode();

        generateCode(rootNode);

        // Ensure the method ends (void return if none emitted)
        mv.visitInsn(RETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
        cw.visitEnd();
    }

    private void generateCode(ASTNode node) {
        if (node == null) return;
        if (node instanceof NumberNode n) {
            generateCode(n);
            return;
        }
        if (node instanceof StringNode n) {
            generateCode(n);
            return;
        }
        if (node instanceof BoolNode n) {
            generateCode(n);
            return;
        }
        if (node instanceof OperationNode n) {
            generateCode(n);
            return;
        }
        if (node instanceof BlockNode n) {
            generateCode(n);
            return;
        }
        if (node instanceof ReturnNode n) {
            generateCode(n);
            return;
        }
        if (node instanceof IdentifierNode n) {
            generateCode(n);
            return;
        }
        // Fallback: visit children to keep traversal going
        for (ASTNode child : node.children()) {
            generateCode(child);
        }
    }

    // --- Overloads for specific node types ---
    private void generateCode(NumberNode node) {
        // Just load the value on the stack
        mv.visitLdcInsn(node.value);
    }

    private void generateCode(StringNode node) {
        // Just load the value on the stack
        mv.visitLdcInsn(node.value);
    }

    private void generateCode(BoolNode node) {
        // Just load the value on the stack
        mv.visitInsn(node.value ? ICONST_1 : ICONST_0);
    }

    private void generateCode(BlockNode node) {
        if (node.statements == null) return;
        for (ASTNode statement : node.statements) {
            generateCode(statement);
        }
    }

    private void generateCode(OperationNode node) {
        generateCode(node.left);
        generateCode(node.right);

        switch (node.operator) {
            case "+" -> mv.visitInsn(IADD);
            case "-" -> mv.visitInsn(ISUB);
            case "*" -> mv.visitInsn(IMUL);
            case "/" -> mv.visitInsn(IDIV);
            case "%" -> mv.visitInsn(IREM);
            case "==" -> emitComparison(IF_ICMPEQ);
            case "!=" -> emitComparison(IF_ICMPNE);
            case "<" -> emitComparison(IF_ICMPLT);
            case "<=" -> emitComparison(IF_ICMPLE);
            case ">" -> emitComparison(IF_ICMPGT);
            case ">=" -> emitComparison(IF_ICMPGE);
            case "&&" -> mv.visitInsn(IAND);
            case "||" -> mv.visitInsn(IOR);
            default -> throw new IllegalArgumentException("Unsupported operator: " + node.operator);
        }
    }

    private void generateCode(ReturnNode node) {
        if (node.returnValue == null) {
            mv.visitInsn(RETURN);
            return;
        }
        generateCode(node.returnValue);
        emitReturnForValue(node.returnValue);
    }

    private void generateCode(IdentifierNode node) {
        // Placeholder: identifier loading will depend on your symbol table / locals strategy
        throw new UnsupportedOperationException("Identifier codegen not implemented for: " + node.value);
    }

    private void emitComparison(int jumpOpcode) {
        Label trueLabel = new Label();
        Label endLabel = new Label();

        mv.visitJumpInsn(jumpOpcode, trueLabel);
        mv.visitInsn(ICONST_0);
        mv.visitJumpInsn(GOTO, endLabel);
        mv.visitLabel(trueLabel);
        mv.visitInsn(ICONST_1);
        mv.visitLabel(endLabel);
    }

    private void emitReturnForValue(ASTNode value) {
        if (value instanceof StringNode) {
            mv.visitInsn(ARETURN);
            return;
        }
        if (value instanceof BoolNode || value instanceof NumberNode || value instanceof OperationNode) {
            mv.visitInsn(IRETURN);
            return;
        }
        mv.visitInsn(RETURN);
    }
}
