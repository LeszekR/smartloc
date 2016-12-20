<?php

//$host = 'localhost';
//$host = 'NAS-RUDNICCY';
//$host = 'pusty_serwer';
$host = htmlspecialchars($_SERVER['SERVER_ADDR']);

//==============================================================================

$bazaDanych;

//------------------------------------------------------------------------------
function exception_error_handler($errno, $errstr, $errfile, $errline ) {
    throw new ErrorException($errstr, $errno, 0, $errfile, $errline);
}
set_error_handler("exception_error_handler");

//------------------------------------------------------------------------------
function polaczBaze() {
    global $host;
    global $bazaDanych;

    if ($bazaDanych == null) {
        try {
            $bazaDanych = pg_pconnect("host=$host dbname='rm_robocza' user='pg' password='alpp'");
        } catch (Exception $ex) {
            alert('Błąd połączenia z bazą: ' . $ex->getMessage());
        }
    }
}

//------------------------------------------------------------------------------
// kolumny - podać jako jeden string rozdzielony przecinkami 
//
// warunki - podać jako jeden string
// - [kolumna] [operator] [wartość]
// - w podwójnym cudzysłowie 
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// np.: sqlSelect('smartloc', 'uzytkownik', 'email, haslo, grupa', "id>'15' AND NOT id='22'");
//
// zwraca tablicę asocjacyjną
//
function sqlSelect($tablica, $kolumny, $warunki) {
    global $bazaDanych;
    try {
        if ($warunki != '') {
            $warunki = 'WHERE ' . $warunki;
        }
        $sql = "SELECT $kolumny FROM smartloc.$tablica $warunki;";
        $rs = pg_query($bazaDanych, $sql);
        return pg_fetch_all($rs);
    } catch (Exception $ex) {
        alert('Błąd odczytu z bazy: ' . $ex->getMessage() . '\n\nZapytanie:\n' . $sql);
    }
}

//------------------------------------------------------------------------------
// kolumny - podać jako jeden string rozdzielony przecinkami 
//
// wartosci - podać jako jeden string :
// - cały w podwójnym cudzysłowie 
// - wartości oddzielone przecinkami
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// np.: 
// sqlInsert('smartloc', 'uzytkownik', "email, haslo, grupa", "'jasio@wp.pl', 0000, 'spedytor'");
//
function sqlInsert($tablica, $kolumny, $wartosci) {
    global $bazaDanych;
    try {
        $sql = "INSERT INTO smartloc.$tablica ($kolumny) VALUES ($wartosci);";
        pg_query($bazaDanych, $sql);
    } catch (Exception $ex) {
        alert('Błąd zapisania do bazy: ' . $ex->getMessage() . '\n\nZapytanie:\n' . $sql);
    }
}


//------------------------------------------------------------------------------
// wartosci - podać jako jeden string :
// - [kolumna] = [wartość]
// - cały w podwójnym cudzysłowie 
// - wartości oddzielone przecinkami
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// warunki - podać jako jeden string
// - [kolumna] [operator] [wartość]
// - cały w podwójnym cudzysłowie 
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// np.: 
// sqlUpdate('smartloc', 'uzytkownik', "email='jasio@wp.pl', haslo=0000, grupa='spedytor'");
//
function sqlUpdate($tablica, $wartosci, $warunki) {
    global $bazaDanych;
    try {
        if ($warunki != '') {
            $warunki = 'WHERE ' . $warunki;
        }
        $sql = "UPDATE smartloc.$tablica SET $wartosci $warunki;";
        pg_query($bazaDanych, $sql);
    } catch (Exception $ex) {
        alert('Błąd update bazy: ' . $ex->getMessage() . '\n\nZapytanie:\n' . $sql);
    }
}

//------------------------------------------------------------------------------
// wartosci - podać jako jeden string :
// - [kolumna] = [wartość]
// - cały w podwójnym cudzysłowie 
// - wartości oddzielone przecinkami
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// warunki - podać jako jeden string
// - [kolumna] [operator] [wartość]
// - cały w podwójnym cudzysłowie 
// - każda wartość tekstowa w pojedynczym cudzysłowie / liczbowa bez cudzysłowu
//
// np.: 
// sqlDelete('smartloc', 'grupa', "id > 12 AND nazwa='15'");
//
function sqlDelete($tablica, $warunki) {
    global $bazaDanych;
    try {
        if ($warunki != '') {
            $warunki = 'WHERE ' . $warunki;
        }
        $sql = "DELETE FROM smartloc.$tablica $warunki;";
        pg_query($bazaDanych, $sql);
    } catch (Exception $ex) {
        alert('Błąd usuwania z bazy: ' . $ex->getMessage() . '\n\nZapytanie:\n' . $sql);
    }
}

//------------------------------------------------------------------------------
function alert($tekst) {
    echo $tekst;
    exit(1);
}
