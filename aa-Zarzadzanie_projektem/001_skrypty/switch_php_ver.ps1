#PHP version to be switched ON
#param ($v = $(throw "Podaj wersję PHP do aktywowania"));


$phpPath = 'c:\IDE\XAMPP\php';
$confPath = 'c:\IDE\XAMPP\apache\conf\extra\';
$confName = 'httpd-xampp~.conf';


#sprawdzenie ktora wersja PHP jest aktualnie aktywna
$vOut;
$vIn;

if ($(Test-Path $phpPath'5' -PathType Container)) {
    #PHP 5 jest teraz NIEaktywny - bo jest folder archiwalny 'php5'
    $vIn = 5;
    $vOut = 7;
}
else {
    #PHP 7 jest teraz NIEaktywny - bo jest folder archiwalny 'php7'
    $vIn = 7;
    $vOut = 5;
}


#zamiana folderow PHP
Rename-Item $phpPath -NewName $phpPath$vOut;
Rename-Item $phpPath$vIn -NewName $phpPath;


#zamiana httpd.conf
$confCurr = $confName.Replace('~',"");

$confOut = $confName.Replace('~',"_php$vOut");
Rename-Item $confPath$confCurr -NewName $confOut;

$confIn = $confName.Replace('~',"_php$vIn");
Rename-Item $confPath$confIn -NewName $confCurr;



#info na konsoli
Write-Host "PHP_$vIn aktywowany.";
