const countToTen = require('./counter');

test('counts to 45 and keeps name', () => {
    const result = countToTen();
    expect(result.count).toBe(45);
    expect(result.name).toBe("Test");
});
