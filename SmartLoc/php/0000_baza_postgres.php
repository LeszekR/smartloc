<?php //

//$bazaDanych;
//
////------------------------------------------------------------------------------
//function polaczBaze() {
//    global $bazaDanych;
//
//    if ($bazaDanych == null) {
//        try {
//            $bazaDanych = new PDO('pgsql:host=localhost; dbname=rm_robocza', 'pg', 'alpp');
//        } catch (Exception $ex) {
//            alert('Błąd połączenia z bazą: ' . $ex->getMessage());
//        }
//    }
//}
//
////------------------------------------------------------------------------------
//function sqlSelect('',$tablica, $kolumny, $warunki) {
//    
//    
//}
//
////------------------------------------------------------------------------------
//function sqlTest() {
//
//    global $bazaDanych;
//    polaczBaze();
//
//    try {
//        $parametry = array('tekst' => 'nowy test');
//        
//        $sql = "INSERT INTO smartloc.grupa (nazwa) VALUES (:tekst);";
//        $zapytanie = $bazaDanych->prepare($sql);
//        $zapytanie->execute($parametry);
//        
//    } catch (Exception $ex) {
//        alert('Błąd zapisu do bazy: ' . $ex->getMessage());
//    }
//}
