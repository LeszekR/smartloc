Tu nalezy trzymaæ wy³¹cznie 1 przenaczony do testow apki dump bazy danych w pliku BEZ ROZSZERZENIA oraz niniejszy README.

Kontener 'zarzur/postgres' w entrypoint 
- tworzy link z /src/script/...sh do /docker-entrypoint-initdb.d/db-init.sh
- wykonuje skrypty w tym folderze w kolejnosci sortowania ich po nazwie (czyli wykonuje ten jeden)

... wyknuje skrypt
- czeka az postgres wystartuje
- potem tworzy uzytkownikow
- potem rozpakowuje baze z /${WORKSPACE}/Baza/db-dump.zip i wczytuje j¹
- potem ustawia uprawnienia

ignoruje skrypty bez rozszerzenia
- docker-entrypoint.sh celowo ignoruje skrypty bez rozszerzenia

