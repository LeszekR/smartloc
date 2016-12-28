<?php

require '0000_baza_danych.php';


//------------------------------------------------------------------------------
// UWAGI:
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
function sqlSelect($tablica, $kolumny='', $warunki='') {
//    if (strpos($tablica, ".") === false) $tablica = 'smartloc.' . $tablica;
    if ($kolumny === '') $kolumny = '*';
    if ($warunki != '') $warunki = 'WHERE ' . $warunki;
    $sql = "SELECT $kolumny FROM $tablica $warunki;";
    return BazaPg::sqlZapytanie($sql, true);
}

//------------------------------------------------------------------------------
// np.: 
// sqlInsert('smartloc', 'uzytkownik', "email, haslo, grupa", "'jasio@wp.pl', 0000, 'spedytor'");
//
function sqlInsert($tablica, $kolumny, $wartosci) {
    $sql = "INSERT INTO smartloc.$tablica ($kolumny) VALUES ($wartosci);";
    BazaPg::sqlZapytanie($sql, false);
}

//------------------------------------------------------------------------------
function sqlIndeksInsert($tablica, $kolumny, $wartosci) {
    
    BazaPg::Begin();

    $sql = "INSERT INTO smartloc.$tablica ($kolumny) VALUES ($wartosci);";
    BazaPg::sqlZapytanie($sql, false);
    
    $i = BazaPg::sqlZapytanie("SELECT MAX(id) AS id FROM smartloc.$tablica;", true);
    
    BazaPg::Commit();
    
    return $i;
}

//------------------------------------------------------------------------------
// np.: 
// sqlUpdate('smartloc', 'uzytkownik', "email='jasio@wp.pl', haslo=0000, grupa='spedytor'");
//
function sqlUpdate($tablica, $wartosci, $warunki) {
    if ($warunki != '') $warunki = 'WHERE ' . $warunki;
    $sql = "UPDATE smartloc.$tablica SET $wartosci $warunki;";
    BazaPg::sqlZapytanie($sql, false);
}

//------------------------------------------------------------------------------
// np.: 
// sqlDelete('smartloc', 'grupa', "id > 12 AND nazwa='Strażnicy Twierdzy'");
//
function sqlDelete($tablica, $warunki) {
    if ($warunki != '') $warunki = 'WHERE ' . $warunki;
    $sql = "DELETE FROM smartloc.$tablica $warunki;";
    BazaPg::sqlZapytanie($sql, false);
}

//------------------------------------------------------------------------------
function alert($tekst) {
    echo $tekst;
    exit(1);
}
