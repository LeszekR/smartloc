<?php

// katalog na tyczasowe zmniejszone zdjęcia
$wyslij = '../dane/zdjecia/tmp/';
$nazwaTmp = 'zdj.jpg';

//------------------------------------------------------------------------------
// wysłanie zdjęcia do hosta
if (isset($_GET["zdjecie"]) && !empty($_GET["zdjecie"])) {

    $plik = '../dane/zdjecia/' . htmlspecialchars($_GET["zdjecie"]);

    if (file_exists($plik)) {

        zmniejszZdjecie($plik);

        // wysłanie zdjęcia do hosta
//        header('Content-Description: File Transfer');
//        header('Content-Type: application/octet-stream');
//        header('Content-Disposition: attachment; filename="' . basename($file) . '"');
//        header('Expires: 0');
//        header('Cache-Control: must-revalidate');
//        header('Pragma: public');

        header('Accept-Ranges:bytes');
        header('Content-Type:image/jpeg');
        header('Content-Length: ' . filesize($wyslij . $nazwaTmp));
        readfile($wyslij . $nazwaTmp);

        // jeżeli zdjęcie było zmniejszone - usunięcie tymczasowego pliku
//        if ($usun)
//            imagedestroy($wyslij);

        exit;
    }
}

//------------------------------------------------------------------------------
function zmniejszZdjecie($plik) {
    
    global $wyslij;
    global $nazwaTmp;
    
    if (isset($_GET["szer"]) && !empty($_GET["szer"])) {

        $tSzer = htmlspecialchars(($_GET["szer"]));
        $tWys = htmlspecialchars(($_GET["wys"]));

        $info = getimagesize($plik);
        $zSzer = $info[0];
        $zWys = $info[1];

        if ($tWys / $tSzer > $zWys / $zSzer) {
            $tWys = $tSzer * $zWys / $zSzer;
        } else {
            $tSzer = $tWys * $zSzer / $zWys;
        }

        switch ($info['mime']) {
            case 'image/jpeg':
                $zdj = imagecreatefromjpeg($plik);
                break;
            case 'image/gif':
                $zdj = imagecreatefromgif($plik);
                break;
            case 'image/png':
                $zdj = imagecreatefrompng($plik);
                break;
        }

        // utworzenie katalogu na tymczasowe małe zdjęcie
        if (!file_exists($wyslij)){
            mkdir($wyslij);
        }
         
        
        // utworzenie zmniejszonego zdjęcia i zapisanie w katalogu tymczasowym
        $tmp = imagecreatetruecolor($tSzer, $tWys);
        $ok = imagecopyresized($tmp, $zdj, 0, 0, 0, 0, $tSzer, $tWys, $zSzer, $zWys);
        imagejpeg($tmp, $wyslij . $nazwaTmp);
    
        
    } else {
        $wyslij = $plik;
    }
}



//        $wyslij = $plik;
//        $usun = false;


        // zmniejszenie zdjęcia
//        if (isset($_GET["pole"]) && !empty($_GET["pole"])) {
//
//            $pole = htmlspecialchars($_GET["pole"]);
//
//            $info = getimagesize($plik);
//            $rozmiar = $info[0]; // * $info[1];
//
//            if ($pole < $rozmiar) {
//
//                $zmniejsz = intval(($pole / $rozmiar) * 40);
//
//                switch ($info['mime']) {
//                    case 'image/jpeg':
//                        $zdj = imagecreatefromjpeg($plik);
//                        break;
//                    case 'image/gif':
//                        $zdj = imagecreatefromgif($plik);
//                        break;
//                    case 'image/png':
//                        $zdj = imagecreatefrompng($plik);
//                        break;
//                }
//
//                $wyslij = 'C:/Programy/004_00_SmartLoc/SmartLoc/dane/zdjecia/tmp/zdj.jpg';
//                $usun = true;
//                imagejpeg($zdj, $wyslij, $zmniejsz);
//            }
//        }
//
