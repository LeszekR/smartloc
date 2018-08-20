
describe("checking correct syntax of email address", function () {

//    let bladEmailSpec = bladEmail;
//    if (typeof module !== 'undefined' && module.exports) 
//        bladEmailSpec = require('../../../../src/js/components/form_field.js').bladEmail;
//    else
//        bladEmailSpec = bladEmail;

    var slownik_stub = {'blad_email': 'Błąd email'};    

    it('should refuse email without front', function () {
        let result = bladEmail('abc.abc.com', slownik_stub);
        expect(result).not.toEqual('');
    });

//    it('should refuse email without middle', function () {
//        let result = bladEmail('abc@.com', slownik_stub);
//        expect(result).not.toEqual('');
//    });
//
//    it('should refuse email without end', function () {
//        let result = bladEmail('abc@abc.co', slownik_stub);
//        expect(result).not.toEqual('');
//    });
//
//    it('should accept correct email', function () {
//        let result = bladEmail('abc@abc.com', slownik_stub);
//        expect(result).toEqual('');
//    });

//    afterAll(function() {
//        console.log('ok');
//    });
    
});