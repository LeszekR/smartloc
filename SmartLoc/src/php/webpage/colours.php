<?php

require __DIR__ . '/../../php/utils/colours_make.php';

$plikGotowy = getColorCss($kolory);

header('Content-Type: text/css');
setcookie('kolor', $colorIndex, -1, '/');

echo $plikGotowy;

