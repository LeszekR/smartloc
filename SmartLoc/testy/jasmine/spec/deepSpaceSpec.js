
describe("Tworzenie obiektu rakiety", function() {
    
    let rakieta;
    
    beforeEach(function () {
        rakieta = new Rakieta('nowa rakietka', 156);
    });
    
    it('should not be undefined', function(){
        expect(rakieta).not.toBe(null);
    })
    
    it('should have name', function(){
        expect(rakieta).not.not.toEqual('');
    })
})