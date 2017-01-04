<?php
require '/php/0003_daj_slownik.php';
$slownik = dajSlownik(false);
?>

<!DOCTYPE html>
<html>
    <head>
        <title>SmartLoc</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <link rel="stylesheet" href="../css/0100_logowanie.css" type="text/css">
        <link rel="stylesheet" type="text/css" href="../css/0003_przyciski.css"> 
        <link id="css_kolory" rel="stylesheet" type="text/css" href="/php/0002_kolory.php?kolor=1"> 

    </head>

    <body>
        <div id="szyba_logowanie">

            <form id="okno_logowanie" action="/php/0010_logowanie.php" method="post" class="okno">
                <div id="log_tytul"><h1>SmartLoc</h1></div>

                <!-- ....................................................... --> 
                <div class="log_dane">
                    <h2><?php echo $slownik["login"]; ?></h2>
                    <input type="text" name="login" class="pole_tekst">
                </div>
                <h3 id="blad_loginu" class="blad_logowania"></h3>

                <!-- ....................................................... --> 
                <div class="log_dane">
                    <h2><?php echo $slownik["haslo"]; ?></h2>
                    <input type="password" name="haslo" class="pole_tekst">
                </div>
                <h3 id="blad_hasla" class="blad_logowania"></h3>

                <!-- ....................................................... --> 
                <div id="log_zapomnialem_haslo">
                    <h2 class="ukryj"><?php echo $slownik["podaj_email"]; ?></h2>
                    <div class="log_dane">
                        <h2 class="ukryj"><?php echo $slownik["email"]; ?></h2>
                        <input type="email" name="mail" class="pole_tekst ukryj">
                    </div>
                    <h3 id="blad_email" class="blad_logowania"></h3>
                </div>

                <!-- ....................................................... --> 
                <div id="log_przyc">
                    <input id="prz_zapomnialem" type="button" class="przycisk" value='<?php echo $slownik["zapomnialem_haslo"]; ?>'>
                    <input id="prz_login" type="submit" class="przycisk" value='<?php echo $slownik["ok"]; ?>'>
                </div>
            </form>
        </div>

    </body>
</html>
