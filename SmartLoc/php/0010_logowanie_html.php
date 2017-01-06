<?php
require '0003_daj_slownik.php';
$slownik = dajSlownik(false);
?>
    <!--.................................................................... -->
    <!--<div class = "log_dane">-->
        <h2 data-tx="login"><?php echo $slownik["login"]; ?></h2>
        <input id="log_login" type="text" class="pole_tekst" form="form_logowanie form_zapomnialem">

        <h2 data-tx="haslo"><?php echo $slownik["haslo"]; ?></h2>
        <input id="log_haslo" type="password" name="log_haslo" class="pole_tekst" form="form_logowanie form_zapomnialem">

        <h3 id="blad_hasla" class="blad_logowania"></h3>
    <!--</div>-->

    <!--.................................................................... -->
    <div class="log_przyc">
        <!-- przyciski w wersji formularza: LOGOWANIE -->
        <input id="prz_zapomnialem" type="button" class="przyc_sredni" 
               data-tx="zapomnialem_haslo" value='<?php echo $slownik["zapomnialem_haslo"]; ?>'>
        <input id="prz_login" type="submit" class="przyc_sredni" 
               data-tx="zaloguj" value='<?php echo $slownik["zaloguj"]; ?>'>
        
        <!-- przyciski w wersji formularza: NOWY UŻYTKOWNIK -->
        <input id="prz_nowy_uzytk_anuluj" type="button" class="przyc_sredni" 
               data-tx="anuluj">
        <input id="prz_nowy_uzytk_zapisz" type="button" class="przyc_sredni" 
               data-tx="ok">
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
