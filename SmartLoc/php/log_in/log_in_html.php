    <!--.................................................................... -->
    <div id="div_login" class="form_dane">
        <h2 data-tx="login" class="form_opis_pola"><?php echo $slownik["login"]; ?></h2>
        <input id="log_login" type="text" name="log_login" class="pole_tekst wymagane">

        <h2 data-tx="haslo" class="form_opis_pola"><?php echo $slownik["haslo"]; ?></h2>
        <input id="log_haslo" type="password" name="log_haslo" class="pole_tekst wymagane">

        <h3 class="blad_form fontAlarm" id="blad_hasla"></h3>

        <div id="blad_log_tekst" style="display:none;">
            <?php echo '{"blad_logowania":"' . $slownik["blad_logowania"] . '",'  .
                         '"puste_pola":"' . $slownik["puste_pola"] . '",'  .
                         '"pusty_login":"' . $slownik["pusty_login"] . '"' .
                         '}'; ?>
        </div>
    </div>

    <!--.................................................................... -->
    <div id="div_log_przyc" class="log_przyc">
        <!-- przyciski w wersji formularza: LOGOWANIE -->
        <input id="prz_zapomnialem" type="button" class="przyc_sredni" 
               data-tx="zapomnialem_haslo" value='<?php echo $slownik["zapomnialem_haslo"]; ?>'>
        <input id="prz_login" type="button" class="przyc_sredni" 
               data-tx="zaloguj" value='<?php echo $slownik["zaloguj"]; ?>'>
        
        <!-- przyciski w wersji formularza: NOWY UŻYTKOWNIK -->
        <input id="prz_nowy_uzytk_anuluj" type="button" class="przyc_sredni" 
               data-tx="anuluj">
        <input id="prz_nowy_uzytk_zapisz" type="button" class="przyc_sredni" 
               data-tx="ok">
    </div>
</form>

<!-- ======================================================================= --> 
<form id="form_zapomnialem" method="post">
    <h2 id="potw_nowe_haslo" data-tx="potw_nowe_haslo"><?php echo $slownik["potw_nowe_haslo"]; ?></h2>

    <!--.................................................................... -->
    <div class="log_przyc">
        <input id="prz_nowe_haslo_anuluj" type="button" class="przyc_sredni" 
               data-tx="nie" value='<?php echo $slownik["nie"]; ?>'>
        <input id="prz_nowe_haslo_ok" type="button" class="przyc_sredni" 
               data-tx="wyslij_nowe_haslo" value='<?php echo $slownik["wyslij_nowe_haslo"]; ?>'>
    </div>
</form>

<!-- ======================================================================= --> 
<script>logowanieInit();</script>
