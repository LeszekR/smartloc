<?php

/**
 * Tworzy połączenie z bazą danych PosgtreSQL i wykonuje zapytania do tej bazy.
 * 
 * Obsługuje *exception*, wykonuje preparedStatements.
 */
$transakcja = true;

//------------------------------------------------------------------------------
function logError($info) {
    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    $log_bledow = $ROOT . '/log/bledy_bazy_danych.txt';
    BazaPg::Rollback();
    $czas = date('y-m-d H:i:s', time());
    $blad = $czas . ' ' . $info . "\n";
    error_log($blad, 3, $log_bledow);
    return $blad;
}

//------------------------------------------------------------------------------
/**
 * @class BazaPg
 */
class BazaPg {

    public static $db;
    private static $prep_stat = [];
    private static $host = "";
    private static $baza = "";
    private static $port = "";

    //......................................................
//    private static function setDataBaseAddr() {
//
//        // poza siecią biurową
////        $ad = gethostbyaddr('192.168.2.254');
////        if (gethostbyaddr('192.168.2.254') === '192.168.2.254') {
////        if (gethostbyname('qnap-ubuntu') === 'qnap-ubuntu') {
////            self::$host = ($_SERVER['SERVER_ADDR']);
////            self::$baza = 'rm_robocza_develop';
////        }
////
////        // w biurze
////        else {
//            $adrStart = htmlspecialchars($_SERVER['DOCUMENT_ROOT']);
//
//            // lokalnie
//            if (strpos($adrStart, '/XAMPP/htdocs/') !== false) {
//                self::$host = ('192.168.2.252');
//                self::$baza = 'rm_robocza_develop';
//            }
//
//            // lokalnie - Dominik
//            else if (strpos ($adrStart, '/Xampp/htdocs/') !== false) {
//                self::$host = ('localhost');
//                self::$baza = 'rm_robocza_develop';
//            }
//
//            // z serwera
//            else {
//                self::$host = ('192.168.2.252');
////                self::$host = ($_SERVER['SERVER_ADDR']);
//                self::$baza = 'rm_robocza_develop';
//            }
////        }
//    }
//    
    //......................................................
    /**
     * Checks connection with database.
     * Usage
     * - CI nodetest calls it via php/ci/is_db_ready.phg to wait with tests until 
     *   the db has been restored in postgres
     * 
     * @return type {number} connected or not
     */
    public static function isDbReady() {
        try {
            @self::polaczBaze();
        }
        catch (Exception $ex) {
            return PGSQL_CONNECTION_BAD;
        }
        return pg_connection_status(self::$db);
    }

    //......................................................
    /**
     * Connects to database.
     * @method polaczBaze
     */
    private static function polaczBaze() {

        if (!isset(self::$db)) {
            $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
            $ini = parse_ini_file($ROOT . '/conf/smartloc.ini');

            $host = $ini['db_host'];
            $port = $ini['db_port'];
            $baza = $ini['db_name'];
            $uzytk = $ini['db_user'];
            $haslo = getenv('PASS_DB');

            self::$db = pg_pconnect("host=$host dbname=$baza port=$port user=$uzytk password=$haslo");

            if (self::$db === FALSE) {
                throw(new PostgresException(self::$db, "Błąd: nie udało się połączyć z bazą danych:" .
                "<br> " . "host=$host dbname=$baza user=$uzytk password=$haslo"));
//                throw(new PostgresException(self::$db, "Błąd: nie udało się połączyć z bazą danych"));
            }
        }
    }

    //......................................................
    public static function prepareStatment($nazwaZapyt, $sql) {

        self::polaczBaze();

        // sprawdzenie czy w bazie jest już ten prepared statement
        if ($nazwaZapyt !== '') {
            $result = @pg_query(self::$db, "SELECT * FROM pg_prepared_statements");
            $pp = array();
            while (($d = pg_fetch_assoc($result)) !== FALSE) {
                $pp[] = $d;
            }
            foreach ($pp as $p) {
                if ($p['name'] === $nazwaZapyt) {

                    // w bazie jest już taki prepared statement
                    return true;
                }
            }
        }

        // tworzymy nowy prepared statement
        try {
            return pg_prepare(self::$db, $nazwaZapyt, $sql);
        }
        catch (PostgresException $e) {
            self::sqlZapyt(null, 'ROLLBACK;');
            echo $e;
            exit(1);
        }
    }

    //......................................................
    public static function Begin() {
        global $transakcja;
        $transakcja = false;
        self::sqlZapyt(null, 'BEGIN;');
    }

    //......................................................
    public static function Commit() {
        global $transakcja;
        $transakcja = true;
        self::sqlZapyt(null, 'COMMIT;');
    }

    //......................................................
    public static function Rollback() {
        global $transakcja;
        $transakcja = true;
        self::sqlZapyt(null, 'ROLLBACK;');
    }

    //......................................................
    public static function sqlZapytanie($nazwaZapyt, $sql, $wartosci = null, $redukujWymiary = true) {
        global $transakcja;
        $maxCzasProbowania = 2;
        $czasStart = microtime(true);
        $wynik;

        do {
            try {
//                if ($transakcja) {
//                    self::sqlZapyt(null, 'BEGIN;');
//                }
                $wynik = self::sqlZapyt($nazwaZapyt, $sql, $wartosci, $redukujWymiary);
//                if ($transakcja) {
//                    self::sqlZapyt(null, 'COMMIT;');
//                }
            }
            catch (DependencyException $e) {
                self::sqlZapyt(null, 'ROLLBACK;');
                echo $e;
            }
            catch (PostgresException $e) {
                self::sqlZapyt(null, 'ROLLBACK;');
                echo $e;
                exit(1);
            }
        }
        while ($wynik === false && microtime(true) < $czasStart + $maxCzasProbowania);

        if (substr($sql, 0, 6) === 'SELECT') {
            return $wynik;
        }
        else {
            return true;
        }
    }

    //......................................................
    private static function sqlZapyt($nazwaZapyt, $sql = null, $wartosci = null, $redukujWymiary = true) {

        self::polaczBaze();

        $result;
        if ($nazwaZapyt === null) {

            // zapytanie bez parametrów od użytkownika - proste
            $result = @pg_query(self::$db, $sql);
        }
        else if ($nazwaZapyt === '') {
            $result = pg_query_params(self::$db, $sql, $wartosci);
        }
        else {

            $nowy_prep_stat;

            // jednorazowy prep.stat. - zostanie zamazany następnym bez nazwy
            if (!in_array($nazwaZapyt, self::$prep_stat)) {
                $nowy_prep_stat = self::prepareStatment($nazwaZapyt, $sql);

                // przechowuję listę utworzonych, żeby szybciej sprawdzać czy taki już jest
                if ($nowy_prep_stat !== false) {
                    array_push(self::$prep_stat, $nazwaZapyt);
                }
            }

            // wykonanie zapytania z parametrami od użytkownika
            $result = pg_execute(self::$db, $nazwaZapyt, $wartosci);
        }


        // obsługa błędu
        if ($result === FALSE) {
            $error = pg_last_error(self::$db);
            $rs = pg_get_result(self::$db);

            if (stripos($error, "deadlock detected") !== false) {
                throw (new DependencyException());
            }
            else {
                throw(new PostgresException($rs, $error, $sql));
            }
        }


        // jeżeli to SELECT - zwrot wartości
        if (substr($sql, 0, 6) === 'SELECT') {

            $wynik = array();
            while (($d = pg_fetch_assoc($result)) !== FALSE) {
                $wynik[] = $d;
            }

            // jeżeli wynik jest pusty
            if (sizeof($wynik) === 0 && $redukujWymiary) {
                return false;
            }

            // jeżeli zapytano o pojedynczą wartość - zwraca tę wartość lub null jeżeli nie znaleziono
            else if (sizeof($wynik) === 1 && $redukujWymiary) {

                if (sizeof($wynik[0]) === 1) {
                    return $wynik[0][key($wynik[0])];
                }

                // jeżeli zapytano o jeden rekord - zwraca tablicę asocjacyjną jednowymiarową
                else {
                    return $wynik[0];
                }
            }

            // jeżeli zapytano o więcej danych - zwraca tablicę asocjacyjną dwuwymiarową
            else {
                return $wynik;
            }
        }
    }

}

//------------------------------------------------------------------------------
class PostgresException extends Exception {

    function __construct($rs, $error, $sql = '') {
        parent::__construct(self::dajBlad($rs, $error, $sql));
    }

    //......................................................
    private static function dajBlad($rs, $error, $sql) {

        $polaBledu = array(
            "PGSQL_DIAG_SEVERITY", "PGSQL_DIAG_SQLSTATE",
            "PGSQL_DIAG_MESSAGE_PRIMARY", "PGSQL_DIAG_MESSAGE_DETAIL",
            "PGSQL_DIAG_MESSAGE_HINT", "PGSQL_DIAG_STATEMENT_POSITION",
            "PGSQL_DIAG_CONTEXT", "PGSQL_DIAG_SOURCE_FILE",
            "PGSQL_DIAG_SOURCE_LINE", "PGSQL_DIAG_SOURCE_FUNCTION");

        $tx = '';

        foreach ($polaBledu as $pole) {
            $tx += $pole . ": " . pg_result_error_field($rs, constant($pole)) . "\n\n";
        }

        return "Postgres:<br>" . $error . "<br><br>Zapytanie SQL:<br>" . $sql . "<br><br>" . " - " . $tx;
    }

    //......................................................
    public function __toString() {

        logError($this->message);

        $tx = $this->message . "<br>";
        $tx .= '================================================================'
                . '============================================================' . "<br>";
        $tx .= 'kod: ' . $this->code . "<br>";
        $tx .= 'plik: ' . $this->file . "<br>";
        $tx .= 'linia: ' . $this->line . "<br>";
        $tx .= '================================================================'
                . '============================================================' . "<br>";
        $tx .= 'trace: ' . "<br>" . str_replace("#", "<br>", $this->getTraceAsString());
        return '<h2>' . $tx . '</h2>';
    }

}

//------------------------------------------------------------------------------
class DependencyException extends PostgresException {

    function __construct($db) {
        parent::__construct($db, "Deadlock w bazie postgres. Powtarzam próbę.");
    }

}

//------------------------------------------------------------------------------
function tworzJSON($dane) {
    $dane = json_encode($dane);
    $dane = preg_replace("/\"(\d+\.*\d*)\"/", '$1', $dane);
    return $dane;
}
