function countToTen() {
    var count = 0;
    var name = "Test";
    for (var i = 0; i < 10; i++) {
        count = count + i;
    }
    return { count: count, name: name };
}

module.exports = countToTen;
