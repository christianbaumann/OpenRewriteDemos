import { RecipeSpec } from '@openrewrite/rewrite/test';
import { javascript } from '@openrewrite/rewrite/javascript';
import { NoVar } from '../src/no-var';

describe('NoVar', () => {
    const spec = new RecipeSpec();

    beforeEach(() => {
        spec.recipe = new NoVar();
    });

    test('converts var to const when variable is never reassigned', async () => {
        await spec.rewriteRun(
            javascript(
                `var name = "Test";`,
                `const name = "Test";`
            )
        );
    });

    test('converts var to let when variable is reassigned', async () => {
        await spec.rewriteRun(
            javascript(
                `var count = 0;
count = 1;`,
                `let count = 0;
count = 1;`
            )
        );
    });

    test('converts var to let in for loop', async () => {
        await spec.rewriteRun(
            javascript(
                `for (var i = 0; i < 10; i++) {}`,
                `for (let i = 0; i < 10; i++) {}`
            )
        );
    });

    test('handles mixed reassigned and non-reassigned variables', async () => {
        await spec.rewriteRun(
            javascript(
                `var count = 0;
var name = "Test";
for (var i = 0; i < 10; i++) {
    count = count + i;
}`,
                `let count = 0;
const name = "Test";
for (let i = 0; i < 10; i++) {
    count = count + i;
}`
            )
        );
    });

    test('does not modify let or const declarations', async () => {
        await spec.rewriteRun(
            javascript(
                `let x = 1;
const y = 2;`
            )
        );
    });
});
