describe('WEJŚCIE NA STRONĘ', function () {
    
    beforeEach(function () {
        cy.visit('');        
    });
    
    it('Logs in to SmartLoc on localhost', function () {

//        cy.pause();

        cy.get('#log_login').type('lesrudni');
        cy.get('#log_haslo').type('rm2002');
        cy.get('#prz_login').click();

//        cy.pause();
    })
    
    it ('Logs again', function() {
        cy.get('#log_login');
    })
})