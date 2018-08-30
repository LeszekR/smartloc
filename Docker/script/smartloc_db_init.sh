# wczytanie bazy danych
echo 'Zaczynam odtworzenie bazy rm_robocza_new';

psql -U postgres -c "CREATE USER rm SUPERUSER PASSWORD \'$PASS_DB_RM\';";
psql -U postgres -c "CREATE ROLE rm WITH LOGIN;";
psql -U postgres -c "CREATE USER pg PASSWORD \'$PASS_DB\';";
psql -U postgres -c "CREATE ROLE pg WITH LOGIN;";

cd /tmp/db;
psql -U postgres -c "CREATE DATABASE rm_robocza_new;";
psql rm_robocza_new < rm_robocza_new.sql -U postgres;

psql -U postgres -d rm_robocza_new -c "GRANT ALL ON SCHEMA smartloc TO pg;";

echo 'Baza zostala odtworzona';