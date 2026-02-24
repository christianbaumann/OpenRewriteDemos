import { ExecutionContext, Recipe, TreeVisitor } from '@openrewrite/rewrite';
import { JavaScriptVisitor } from '@openrewrite/rewrite/javascript';
import { J } from '@openrewrite/rewrite/java';
import { JS } from '@openrewrite/rewrite/javascript';
import { create, Draft } from 'mutative';

/**
 * Replace `var` declarations with `let` or `const` based on reassignment analysis.
 *
 * - `const` if the variable is never reassigned
 * - `let` if the variable is reassigned (assignment, compound assignment, or unary update)
 *
 * Demonstrates:
 * - Two-phase analysis: collect reassigned names, then transform
 * - Modifier mutation via mutative
 */
export class NoVar extends Recipe {
    readonly name = "dev.christianbaumann.NoVar";
    readonly displayName = "Replace var with let/const";
    readonly description = "Converts ES5 var declarations to ES6 let or const based on scope analysis.";

    async editor(): Promise<TreeVisitor<any, ExecutionContext>> {
        return new NoVarVisitor();
    }
}

/**
 * Collects all identifier names that are targets of assignments or unary updates.
 */
class AssignmentCollector extends JavaScriptVisitor<ExecutionContext> {
    readonly targets = new Set<string>();

    protected async visitAssignment(assignment: J.Assignment, ctx: ExecutionContext): Promise<J | undefined> {
        if (assignment.variable.kind === J.Kind.Identifier) {
            this.targets.add((assignment.variable as J.Identifier).simpleName);
        }
        return super.visitAssignment(assignment, ctx);
    }

    protected async visitAssignmentOperation(assignOp: J.AssignmentOperation, ctx: ExecutionContext): Promise<J | undefined> {
        if (assignOp.variable.kind === J.Kind.Identifier) {
            this.targets.add((assignOp.variable as J.Identifier).simpleName);
        }
        return super.visitAssignmentOperation(assignOp, ctx);
    }

    protected async visitUnary(unary: J.Unary, ctx: ExecutionContext): Promise<J | undefined> {
        if (unary.expression.kind === J.Kind.Identifier) {
            this.targets.add((unary.expression as J.Identifier).simpleName);
        }
        return super.visitUnary(unary, ctx);
    }
}

/**
 * Transforms `var` declarations to `let` or `const`.
 */
class NoVarVisitor extends JavaScriptVisitor<ExecutionContext> {
    private reassignedNames: Set<string> | null = null;

    protected async visitJsCompilationUnit(cu: JS.CompilationUnit, ctx: ExecutionContext): Promise<J | undefined> {
        // Phase 1: collect all reassigned variable names
        const collector = new AssignmentCollector();
        await collector.visit(cu, ctx);
        this.reassignedNames = collector.targets;

        // Phase 2: normal traversal applies transformations
        return super.visitJsCompilationUnit(cu, ctx);
    }

    protected async visitVariableDeclarations(
        decl: J.VariableDeclarations,
        ctx: ExecutionContext
    ): Promise<J | undefined> {
        const visited = await super.visitVariableDeclarations(decl, ctx);
        if (!visited) return visited;

        const vd = visited as J.VariableDeclarations;

        // Only transform var declarations
        const varModifier = vd.modifiers.find(m => m.keyword === 'var');
        if (!varModifier) return vd;

        // Determine if any declared variable is reassigned
        const isReassigned = this.hasReassignedVariable(vd);
        const newKeyword = isReassigned ? 'let' : 'const';

        // Replace the modifier keyword
        return create(vd, (draft: Draft<J.VariableDeclarations>) => {
            draft.modifiers = draft.modifiers.map(m => {
                if (m.keyword === 'var') {
                    return { ...m, keyword: newKeyword };
                }
                return m;
            });
        });
    }

    private hasReassignedVariable(vd: J.VariableDeclarations): boolean {
        if (!this.reassignedNames) return true; // fallback: use let

        for (const rp of vd.variables) {
            const named = rp.element;
            if (named.name.kind === J.Kind.Identifier) {
                const name = (named.name as J.Identifier).simpleName;
                if (this.reassignedNames.has(name)) return true;
            }
        }
        return false;
    }
}
