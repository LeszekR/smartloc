<!DOCTYPE html>
<html>
    <head>
        <title>SmartLoc</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <link rel="stylesheet" type="text/css" href="./src/css/0003_przyciski.css"> 
        <link id="css_kolory" rel="stylesheet" type="text/css" href="./src/php/webpage/colours.php"> 

        <script src="../src/js/lib/jquery-3.1.1.min.js"></script>
        <script src="../src/js/lib/jquery-ui.min.js"></script>

        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <link rel="stylesheet" type="text/css" href="./src/css/0100_logowanie.css">
        <link rel="stylesheet" type="text/css" href="./src/css/0003_przyciski.css">
        <script src="../src/js/dialog/window_log_in.js"></script>
        <script src="../src/js/components/form_field.js"></script>

    </head>

    <body>
        <div id="szyba_logowanie">
            <div id="okno_logowanie" class="okno">
                <div class="okno_tytul">SmartLoc</div>
                <form id="form_logowanie" class="form_dane">
                    <?php
                    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
                    require $ROOT . './src/php/utils/dictionary.php';
                    $slownik = dajSlownik(false);
                    require $ROOT . './src/php/log_in/log_in_html.php';
                    ?>
            </div>
        </div>
    </body>
</html>

