<?php
require '0003_daj_slownik.php';
$slownik = dajSlownik(false);
?>

<!--<form id="form_logowanie" action="/php/0010_logowanie.php" method="post">-->

    <!--.................................................................... -->
    <!--<div class = "log_dane">-->
        <h2 data-tx="login"><?php echo $slownik["login"]; ?></h2>
        <input type="text" name="login" class="pole_tekst" form="form_logowanie form_zapomnialem">

        <h2 data-tx="haslo"><?php echo $slownik["haslo"]; ?></h2>
        <input type="password" name="haslo" class="pole_tekst">

        <h3 id="blad_hasla" class="blad_logowania"></h3>
    <!--</div>-->

    <!--.................................................................... -->
    <div class="log_przyc">
        <input id="prz_zapomnialem" type="button" class="przyc_sredni" 
               data-tx="zapomnialem_haslo" value='<?php echo $slownik["zapomnialem_haslo"]; ?>'>
        <input id="prz_nowy_uzytk_anuluj" type="button" class="przyc_sredni" 
               data-tx="anuluj">
        <input id="prz_login" type="submit" class="przyc_sredni" 
               data-tx="ok" value='<?php echo $slownik["zaloguj"]; ?>'>
    </div>
</form>

<!-- ======================================================================= --> 
<form id="form_zapomnialem" action="0010_nowe_haslo.php" method="post">
    <h2 id="potw_nowe_haslo" data-tx="potw_nowe_haslo"><?php echo $slownik["potw_nowe_haslo"]; ?></h2>

    <!--.................................................................... -->
    <div class="log_przyc">
        <input id="prz_nowe_haslo_anuluj" type="button" class="przyc_sredni" 
               data-tx="nie" value='<?php echo $slownik["nie"]; ?>'>
        <input id="prz_nowe_haslo_ok" type="submit" class="przyc_sredni" 
               data-tx="wyslij_nowe_haslo" value='<?php echo $slownik["wyslij_nowe_haslo"]; ?>'>
    </div>
</form>

<!-- ======================================================================= --> 
<script>logowanieInit();</script>
