import * as fs from 'fs';
import * as path from 'path';
import { ExecutionContext, SourceFile, TreePrinters } from '@openrewrite/rewrite';
import { ProjectParser } from '@openrewrite/rewrite/javascript';
import { NoVar } from './no-var';

/**
 * Applies the NoVar recipe to JS files in a project directory.
 * Usage: npx ts-node src/run.ts [project-path]
 */
async function main() {
    const projectPath = process.argv[2] || path.resolve(__dirname, '../../');

    console.log(`\nParsing project: ${projectPath}\n`);

    const parser = new ProjectParser(projectPath, {
        exclusions: ['node_modules', 'dist', 'recipe', '.git', '.moderne'],
        fileFilter: (f) => f.endsWith('.js') && !f.endsWith('.test.js'),
    });

    const ctx = new ExecutionContext();
    const recipe = new NoVar();
    const visitor = await recipe.editor();

    let changed = 0;
    for await (const sourceFile of parser.parse()) {
        const result = await visitor.visit(sourceFile, ctx);
        if (result && result !== sourceFile) {
            const printed = await TreePrinters.print(result as SourceFile);
            const filePath = path.resolve(projectPath, sourceFile.sourcePath);
            fs.writeFileSync(filePath, printed);
            console.log(`  Modified: ${sourceFile.sourcePath}`);
            changed++;
        }
    }

    if (changed === 0) {
        console.log('No changes needed.');
    } else {
        console.log(`\n${changed} file(s) modified.`);
    }
}

main().catch(err => {
    console.error(err);
    process.exit(1);
});
