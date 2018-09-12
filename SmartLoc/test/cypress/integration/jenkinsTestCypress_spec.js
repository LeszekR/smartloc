describe('TESTUJĘ JENKINSA', function () {
    it('prints something', function () {
        cy.log("Probny msg z testu cypress w pipeline Jenkins");
    })
    it('dodaje 5 i 3', function() {
        let wynik = 5+3;
        expect(wynik).to.equal(8);
    })
})