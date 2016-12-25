function testPostgres() {
    ajaxGet(wynikZapytBazy, '/php/0000_aaa_test_postgres.php', false);
}
function wynikZapytBazy(tekst) {
    dajElemPoId("dialog_tresc").innerHTML = tekst;
    pokazDialog();
}