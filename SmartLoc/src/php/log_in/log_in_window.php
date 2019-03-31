<!DOCTYPE html>
<html>
    <head>
        <title>SmartLoc</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <!--<script src="https://ajax.aspnetcdn.com/ajax/jQuery/jquery-3.3.1.min.js"></script>-->
        <!--<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.3.1/jquery.min.js"></script>-->
        <script src="../lib/js/jquery-3.1.1.min.js"></script>

        <!--<script src="http://ajax.googleapis.com/ajax/libs/jquery/2.1.1/jquery.min.js"></script>-->
        <script src="../lib/js/jquery-ui.min.js"></script>

        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
<!--        <link id="css_kolory" rel="stylesheet" type="text/css" href="./php/colors/get_color_arr_templ.php"> -->
        <!--<link id="css_kolory" rel="stylesheet" type="text/css" href="./php/colors/get_color_arr_templ.php">--> 
        <link id="css_kolory" rel="stylesheet" type="text/css" href="../../php/colors/get_color_file.php"> 
        <link rel="stylesheet" type="text/css" href="../../css/0100_logowanie.css">
        <link rel="stylesheet" type="text/css" href="../../css/0003_przyciski.css">
        <script src="../js/dialog/window_log_in.js"></script>
        <script src="../js/components/form_field.js"></script>

    </head>

    <body>
        <div id="szyba_logowanie">
            <div id="okno_logowanie" class="okno">
                <div class="okno_tytul">SmartLoc</div>
                <form id="form_logowanie" class="form_dane">
                    <?php
    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
                    require __DIR__ . '/../utils/dictionary.php';
                    $slownik = dajSlownik(false);
                    require __DIR__ . '/../log_in/log_in_html.php';
                    ?>
            </div>
        </div>
    </body>
</html>

