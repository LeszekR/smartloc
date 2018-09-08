Tu nalezy trzymaæ wy³¹cznie 1 przenaczony do testow apki dump bazy danych w pliku BEZ ROZSZERZENIA oraz niniejszy README.

Kontener 'zarzur/postgres' w entrypoint 
- tworzy link z /src/script/...sh do /docker-entrypoint-initdb.d/0-usr-init.sh
- tworzy link z /src/baza/...sql do /docker-entrypoint-initdb.d/1-db-dump
- wykonuje te skrypty w kolejnosci sortowania ich po nazwie

... wyoknuje pierwszy skrypt
- czeka az postgres wystartuje
- potem tworzy uzytkownikow
- potem wczytuje baze z 1-db-dump
- potem ustawia uprawnienia

.. ignoruje drugi skrypt
- ten nie zostaje wykonany poniewaz docker-entrypoint.sh celowo ignoruje skrypty bez rozszerzenia
- dzieki temu pierwszy skrypt ma szanse wstawic wczytanie bazy pomiedzy utworzenie uzytkownikow a nadanie im uprawnien
