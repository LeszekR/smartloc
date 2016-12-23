function testPostgres() {
    ajaxGet(wynik, '/php/0000_aaa_test_postgres.php', false);
}
function wynik(tekst) {
    dajElemPoId("dialog_tresc").innerHTML = tekst;
    pokazDialog();
}