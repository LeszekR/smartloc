<?php

require '0000_baza_danych.php';

//------------------------------------------------------------------------------
// UWAGI:
// 
// tablica - podawać zawsze razem z nazwą schemy - np.: 'smartloc.uzytkownik'
// 
// kolumny - podawać jako jeden string rozdzielony przecinkami 
//
// warunki - podawać jako jeden string
// - [kolumna] [operator] [wartość]
// - w podwójnym cudzysłowie 
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// wartosci - podawać jako jeden string :
// - dla INSERT : string rozdzielony przecinkami
// - dla UPDATE : [kolumna] = [wartość]
// - cały w podwójnym cudzysłowie 
// - wartości oddzielone przecinkami
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu

/* Domyślnie każde zapytanie wykonywane jest jako transakcja.
 * 
 * Gdy kilka zapytań ma ma być zostać wykonanych w ramach większej transakcji należy: 
 * - najpierw wykonać BazaPostgres::sqlBegin()
 * - teraz wykonać wszytkie potrzebne składniki transakcji
 * - zakończyc przez  BazaPostgres::sqlCommit() 
 */

//------------------------------------------------------------------------------
// np.: sqlSelect('smartloc', 'uzytkownik', 'email, haslo, grupa', "id>15 AND NOT imie='Jasio'");
// zwraca 2 możliwe wartości:
// 
// 1. jeżeli zapytano o pojedynczą wartość - zwraca tę wartość lub null jeżeli nie znaleziono
// 2. jeżeli zapytano o jeden lub więcej rekordów - zwraca tablicę asocjacyjną
//
function sqlSelect($tablica, $kolumny = '', $warunki = '', $wartosci = []) {
    if ($kolumny === '')
        $kolumny = '*';
    if ($warunki != '')
        $warunki = 'WHERE ' . $warunki;
    $sql = "SELECT $kolumny FROM $tablica $warunki;";
    return BazaPg::sqlZapytanie('', $sql, $wartosci);
}

//------------------------------------------------------------------------------
// np.: 
// sqlInsert('smartloc', 'uzytkownik', "email, haslo, grupa", "'jasio@wp.pl', 0000, 'spedytor'");
//
function sqlInsert($nazwaZapyt, $tablica, $kolumny, $parametry, $wartosci) {
    $sql = "INSERT INTO $tablica ($kolumny) VALUES ($parametry);";
    BazaPg::sqlZapytanie($nazwaZapyt, $sql, $wartosci);
}

//------------------------------------------------------------------------------
function sqlIndeksInsert($nazwaZapyt='', $tablica, $kolumny, $parametry, $wartosci) {
    BazaPg::Begin();
    sqlInsert($nazwaZapyt, $tablica, $kolumny, $parametry, $wartosci);
    $i = sqlSelect("$tablica", "MAX(id) AS id");
    BazaPg::Commit();
    return $i;
}

//------------------------------------------------------------------------------
// np.: 
// sqlUpdate('smartloc', 'uzytkownik', "email='jasio@wp.pl', haslo=0000, grupa='spedytor'");
//
function sqlUpdate($nazwaZapyt='', $tablica, $kolumny, $warunki, $kryteriaOrazWartosci) {
    if ($warunki != '')
        $warunki = 'WHERE ' . $warunki;
    $sql = "UPDATE $tablica SET $kolumny $warunki;";
    BazaPg::sqlZapytanie($nazwaZapyt, $sql, $kryteriaOrazWartosci);
}

//------------------------------------------------------------------------------
// np.: 
// sqlDelete('smartloc', 'grupa', "id > 12 AND nazwa='Strażnicy Twierdzy'");
//
function sqlDelete($nazwaZapyt='', $tablica, $warunki, $kryteria) {
    if ($warunki != '')
        $warunki = 'WHERE ' . $warunki;
    $sql = "DELETE FROM $tablica $warunki;";
    BazaPg::sqlZapytanie($nazwaZapyt, $sql, $kryteria);
}

//------------------------------------------------------------------------------
function alert($tekst) {
    echo $tekst;
    exit(1);
}
