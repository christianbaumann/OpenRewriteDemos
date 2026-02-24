import { JavaScript, RecipeMarketplace } from '@openrewrite/rewrite';
import { NoVar } from './no-var';

export { NoVar } from './no-var';

export async function activate(marketplace: RecipeMarketplace) {
    await marketplace.install(NoVar, JavaScript);
}
