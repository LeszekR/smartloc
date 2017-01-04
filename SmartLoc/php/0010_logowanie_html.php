<?php
require '0003_daj_slownik.php';
$slownik = dajSlownik(false);
?>

<body onload="logowanieInit()">

    <div id="szyba_logowanie" class="ukryj">

        <div id="okno_logowanie" class="okno">

            <div id="log_tytul"><h1>SmartLoc</h1></div>

            <form id="form_logowanie" action="/php/0010_logowanie.php" method="post" class="okno">

                <!--................................................... -->
                <div class = "log_dane">
                    <h2 data-tx="login"><?php echo $slownik["login"]; ?></h2>
                    <input type="text" name="login" class="pole_tekst" form="form_logowanie form_zapomnialem">
                </div>
                <h3 id="blad_loginu" class="blad_logowania"></h3>

                <!-- ................................................... --> 
                <div class="log_dane">
                    <h2 data-tx="haslo"><?php echo $slownik["haslo"]; ?></h2>
                    <input type="password" name="haslo" class="pole_tekst">
                </div>
                <div id="powtorz_haslo" class="log_dane">
                    <h2 data-tx="powtorz_haslo"><?php echo $slownik["powtorz_haslo"]; ?></h2>
                    <input type="password" name="haslo" class="pole_tekst">
                </div>
                <h3 id="blad_hasla" class="blad_logowania"></h3>

                <!-- ................................................... --> 
                <div id="log_mail" class="log_dane">
                    <h2 data-tx="email"><?php echo $slownik["email"]; ?></h2>
                    <input type="email" name="mail" class="pole_tekst">
                </div>
                <h3 id="blad_email" class="blad_logowania"></h3>

                <!-- ................................................... --> 
                <div class="log_przyc">
                    <input id="prz_zapomnialem" type="button" class="przycisk" 
                           data-tx="zapomnialem_haslo" value='<?php echo $slownik["zapomnialem_haslo"]; ?>'>
                    <input id="prz_nowy_uzytk_anuluj" type="button" class="przycisk" 
                           data-tx="anuluj">
                    <input id="prz_login" type="submit" class="przycisk" 
                           data-tx="ok" value='<?php echo $slownik["zaloguj"]; ?>'>
                </div>
            </form>

            <!-- ======================================================= --> 
            <form id="form_zapomnialem" action="0010_nowe_haslo.php" method="post" class="ukryj">
                <h2 id="potw_nowe_haslo" data-tx="potw_nowe_haslo"><?php echo $slownik["potw_nowe_haslo"]; ?></h2>

                <!-- ................................................... --> 
                <div class="log_przyc">
                    <input id="prz_nowe_haslo_anuluj" type="button" class="przycisk" 
                           data-tx="nie" value='<?php echo $slownik["nie"]; ?>'>
                    <input id="prz_nowe_haslo_ok" type="submit" class="przycisk" 
                           data-tx="nowe_haslo" value='<?php echo $slownik["nowe_haslo"]; ?>'>
                </div>
            </form>

        </div>
    </div>
</body>
