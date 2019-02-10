<?php

//------------------------------------------------------------------------------
// UWAGI:
//
// nazwaZapytania - możliwości
// - jeżeli nazwa = null lub nazwa = ''  - zostanie utworzony nowy prepared statement
// - jeżeli nazwa zostanie podana to 
//    * jeśli to pierwsze takie zapytanie w tej sesji - zostanie utworzony nowy prepared statement
//    * jeśli to kolejne takie zapytanie w tej sesji - zostanie wykorzystany gotowy prepared statement
//   
// tablica - podawać zawsze razem z nazwą schemy - np.: 'smartloc.uzytkownik'
// 
// kolumny - podawać jako jeden string rozdzielony przecinkami 
// - dla update: [kolumna] = [parametr]
//
// warunki - podawać jako jeden string SQL:
// - [kolumna] [operator] [kolejny parametr, np: $2] [spójnik sql] ... itd
// - w podwójnym cudzysłowie 
// - każdy parametr tekstowy w pojedynczym cudzysłowie / liczbowy bez cudzysłowu
//
// parametry - podawać jako jeden string SQL:
// - kolejne parametry oddzielone przecinkami
// - każdy parametr z kolejnym numerem, np: $1, $2, $3 ... itd 
// - w podwójnym cudzysłowie 
// - każdy parametr tekstowy w pojedynczym cudzysłowie / liczbowy bez cudzysłowu
//
// kryteria | wartosci | $wartosciOrazKryteria - podawać jako array():
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
// - wspólna numeracja: najpierw po kolei wartości, potem dalej kryteria
//
/* Gdy kilka zapytań ma ma być zostać wykonanych w ramach większej transakcji należy: 
 * - najpierw wykonać BazaPostgres::sqlBegin()
 * - teraz wykonać wszytkie potrzebne składniki transakcji
 * - zakończyc przez  BazaPostgres::sqlCommit() 
 */

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_engine.php';
require __DIR__ . '/../utils/sanitation.php';
require __DIR__ . '/../utils/send_data.php';

//------------------------------------------------------------------------------
// zwraca 2 możliwe wartości:
// 
// 1. jeżeli zapytano o pojedynczą wartość - zwraca tę wartość lub null jeżeli nie znaleziono
// 2. jeżeli zapytano o jeden lub więcej rekordów - zwraca tablicę asocjacyjną
//
function sqlSelect($nazwaZapyt, $tablica, $kolumny = '', $warunki = '', $wartosci = []) {
    if ($kolumny === '')
        $kolumny = '*';
    if ($warunki != '')
        $warunki = ' WHERE ' . $warunki;
    $sql = 'SELECT ' . $kolumny . ' FROM ' . $tablica . $warunki . ';';
    return BazaPg::sqlZapytanie($nazwaZapyt, $sql, $wartosci);
}

//------------------------------------------------------------------------------
function sqlInsert($nazwaZapyt, $tablica, $kolumny, $wartosci) {
    $parametry = paramString($kolumny);
    $sql = "INSERT INTO $tablica ($kolumny) VALUES ($parametry);";
    return BazaPg::sqlZapytanie($nazwaZapyt, $sql, $wartosci);
}

//------------------------------------------------------------------------------
function sqlIndeksInsert($nazwaZapyt, $tablica, $kolumny, $wartosci) {

    BazaPg::Begin();
    $ok = sqlInsert($nazwaZapyt, $tablica, $kolumny, $wartosci);
    if ($ok) {
        $i = sqlSelect('',"$tablica", "MAX(id) AS id");
    }
    BazaPg::Commit();

    if ($ok) {
        return $i;
    }
    else {
        return false;
    }
}

//------------------------------------------------------------------------------
function sqlUpdate($nazwaZapyt, $tablica, $kolumny, $warunki, $wartosciOrazKryteria) {
    if ($warunki != '')
        $warunki = ' WHERE ' . $warunki;
    $sql = 'UPDATE ' . $tablica . ' SET ' . $kolumny . $warunki . ';';
    BazaPg::sqlZapytanie($nazwaZapyt, $sql, $wartosciOrazKryteria);
}

//------------------------------------------------------------------------------
function sqlDelete($nazwaZapyt, $tablica, $warunki, $kryteria) {
    if ($warunki != '')
        $warunki = ' WHERE ' . $warunki;
    $sql = 'DELETE FROM ' . $tablica . $warunki . ';';
    BazaPg::sqlZapytanie($nazwaZapyt, $sql, $kryteria);
}

//------------------------------------------------------------------------------
function sqlExists($nazwaZapyt, $tablica, $warunki, $kryteria) {
    if ($warunki != '')
        $warunki = ' WHERE ' . $warunki;
    $sql = 'SELECT EXISTS (SELECT * FROM ' . $tablica . $warunki . ');';
    return BazaPg::sqlZapytanie($nazwaZapyt, $sql, $kryteria);
}

//------------------------------------------------------------------------------
function alert($tekst) {
    echo $tekst;
    exit(1);
}

//------------------------------------------------------------------------------
function paramString($kolumny) {
    $params = '';
    str_replace(' ', '', $kolumny);
    $kl = explode(',', $kolumny);
    for ($i = 1; $i <= count($kl); $i++) {
        $params .= ',$' . $i;
    }
    return substr($params, 1);
}

//------------------------------------------------------------------------------
function columnValueString($kolumny, $startIdx = 1) {
    $columnValueStr = '';
    str_replace(' ', '', $kolumny);
    $kl = explode(',', $kolumny);
    for ($i = 0; $i < count($kl); $i++) {
        $columnValueStr .= ',' . $kl[$i] . '=$' . ($i + $startIdx);
    }
    return substr($columnValueStr, 1);
}