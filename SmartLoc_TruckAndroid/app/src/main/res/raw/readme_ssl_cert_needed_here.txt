Aby mozliwe bylo polaczenie SmartLoc na emulatorze z lokalnym serwerem SmartLoc przez HTTPS
nalezy tu umiescic self-signed certyfikat wygenerowany lokalnie dla twojego Apache.

Pelna instrukcja: ...SmartLoc\aa-Zarzadzanie_projektem\000_harmonogram\Smartloc_manual.doc

W skrocie:
Utworz swoj certyfikat SSL dla lokalnego Apache.
Certyfikat musi zawierac Alternate Server Name: IP.1 = 10.0.2.2
Nazwa pliku z certyfikatem: smartloc_for_emulator.crt
Skopiuj go tutaj.
