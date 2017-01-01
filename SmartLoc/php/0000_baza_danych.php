<?php

$transakcja = true;

//------------------------------------------------------------------------------
function zapiszBlad($info) {
    $log_bledow = "../log/bledy_bazy_danych.txt";
    BazaPg::Rollback();
    $czas = date('Y-M-D h:i:s', time());
    $blad = $czas . $info . "\n";
    error_log($blad, 3, $log_bledow);
}

//------------------------------------------------------------------------------
class BazaPg {

    public static $db;

    //......................................................
    private static function polaczBaze() {

        $host = htmlspecialchars($_SERVER['SERVER_ADDR']);
        $baza = 'rm_robocza';
        $uzytk = 'pg';
        $haslo = 'alpp';

        self::$db = @pg_pconnect("host=$host dbname=$baza user=$uzytk password=$haslo");

        if (self::$db === FALSE) {
            throw(new PostgresException(self::$db, "Błąd: nie udało się połączyć z bazą danych:"));
        }
    }

    //......................................................
    public static function Begin() {
        global $transakcja;
        $transakcja = false;
        self::sqlZapyt('BEGIN;', false);
    }

    //......................................................
    public static function Commit() {
        global $transakcja;
        $transakcja = true;
        self::sqlZapyt('COMMIT;', false);
    }

    //......................................................
    public static function Rollback() {
        global $transakcja;
        $transakcja = true;
        self::sqlZapyt('ROLLBACK;', false);
    }

    //......................................................
    public static function sqlZapytanie($sql, $select) {
        global $transakcja;
        $maxCzasProbowania = 2000;
        $czasStart = microtime(true);
        $wynik;

        do {
            try {
                if ($transakcja) {
                    self::sqlZapyt('BEGIN;', false);
                }
                $wynik = self::sqlZapyt($sql, $select);
                if ($transakcja) {
                    self::sqlZapyt('COMMIT;', false);
                }
            } catch (DependencyException $e) {
                self::sqlZapyt("ROLLBACK;", false);
                echo $e;
            } catch (PostgresException $e) {
                self::sqlZapyt("ROLLBACK;", false);
                echo $e;
                exit(1);
            }
        } while ($wynik === false & microtime(false) < $czasStart + $maxCzasProbowania);

        if ($select)
            return $wynik;
    }

    //......................................................
    private static function sqlZapyt($sql, $select) {
        if (!isset(self::$db)) {
            self::polaczBaze();
        }

        $result = @pg_query(self::$db, $sql);

        if ($result === FALSE) {
            $error = pg_last_error(self::$db);
            $rs = pg_get_result(self::$db);

            if (stripos($error, "deadlock detected") !== false) {
                throw (new DependencyException());
            } else {
                throw(new PostgresException($rs, $error, $sql));
            }
        }

        if ($select) {

            $wynik = array();
            while (($d = pg_fetch_assoc($result)) !== FALSE) {
                $wynik[] = $d;
            }

            // jeżeli wynik jest pusty
            if (sizeof($wynik) === 0) {
                return false;
            }

            // jeżeli zapytano o pojedynczą wartość - zwraca tę wartość lub null jeżeli nie znaleziono
            else if (sizeof($wynik) === 1) {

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

    function __construct($rs, $error, $msg) {
        parent::__construct(self::dajBlad($rs, $error, $msg));
    }

    //......................................................
    private static function dajBlad($rs, $error, $msg) {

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

        return "Postgres:<br>" . $error . "<br><br>Zapytanie SQL:<br>" . $msg . "<br><br>" . " - " . $tx;
    }

    //......................................................
    public function __toString() {
        
        zapiszBlad($this->message);
        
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
