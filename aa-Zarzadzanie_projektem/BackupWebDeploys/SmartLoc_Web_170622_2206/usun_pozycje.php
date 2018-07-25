<?php


$adr = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
require $adr . '/php/0000_baza_zapytania_proste.php';


$sql = 'DELETE FROM smartloc.pozycja '
        . 'WHERE id NOT IN '
        . '(SELECT n_poz FROM smartloc.wiadomosc)'
        . ' AND id NOT IN '
        . '(SELECT o_poz FROM smartloc.wiadomosc)'
        . 'AND id NOT IN '
        . '(SELECT c_poz FROM smartloc.wiadomosc)';

BazaPg::sqlZapytanie('', $sql, []);
