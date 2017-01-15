--
-- PostgreSQL database dump
--

SET statement_timeout = 0;
SET lock_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SET check_function_bodies = false;
SET client_min_messages = warning;

SET search_path = smartloc, pg_catalog;

ALTER TABLE IF EXISTS ONLY smartloc.wiadomosc DROP CONSTRAINT IF EXISTS wiadomosc_zdjecie_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.wiadomosc DROP CONSTRAINT IF EXISTS wiadomosc_o_poz_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.wiadomosc DROP CONSTRAINT IF EXISTS wiadomosc_n_poz_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.wiadomosc DROP CONSTRAINT IF EXISTS wiadomosc_c_poz_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.uzytkownik DROP CONSTRAINT IF EXISTS uzytkownik_grupa_id_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa_uprawnienie DROP CONSTRAINT IF EXISTS grupa_uprawnienie_uprawnienie_id_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa_uprawnienie DROP CONSTRAINT IF EXISTS grupa_uprawnienie_grupa_id_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.zlecenie_monitorowane DROP CONSTRAINT IF EXISTS zlecenie_monitorowane_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.zdjecie DROP CONSTRAINT IF EXISTS zdjecie_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.wiadomosc DROP CONSTRAINT IF EXISTS wiadomosc_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.uzytkownik DROP CONSTRAINT IF EXISTS uzytkownik_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.uprawnienie DROP CONSTRAINT IF EXISTS uprawnienie_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.sms_braki DROP CONSTRAINT IF EXISTS sms_braki_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.pozycja DROP CONSTRAINT IF EXISTS pozycja_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.kierowca_monitorowany DROP CONSTRAINT IF EXISTS kierowca_monitorowany_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa_uprawnienie DROP CONSTRAINT IF EXISTS grupa_uprawnienia_pk;
ALTER TABLE IF EXISTS ONLY smartloc.grupa DROP CONSTRAINT IF EXISTS grupa_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.geofencing DROP CONSTRAINT IF EXISTS geofencing_pkey;
ALTER TABLE IF EXISTS smartloc.zdjecie ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.wiadomosc ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.uzytkownik ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.uprawnienie ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.sms_braki ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.pozycja ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.grupa ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.geofencing ALTER COLUMN id DROP DEFAULT;
DROP SEQUENCE IF EXISTS smartloc.zdjecie_id_seq;
DROP TABLE IF EXISTS smartloc.zdjecie;
DROP SEQUENCE IF EXISTS smartloc.wiadomosc_id_seq;
DROP SEQUENCE IF EXISTS smartloc.uzytkownik_id_seq;
DROP TABLE IF EXISTS smartloc.uzytkownik;
DROP SEQUENCE IF EXISTS smartloc.uprawnienie_id_seq;
DROP TABLE IF EXISTS smartloc.uprawnienie;
DROP SEQUENCE IF EXISTS smartloc.sms_braki_id_seq;
DROP TABLE IF EXISTS smartloc.sms_braki;
DROP SEQUENCE IF EXISTS smartloc.pozycja_id_seq;
DROP TABLE IF EXISTS smartloc.grupa_uprawnienie;
DROP SEQUENCE IF EXISTS smartloc.grupa_id_seq;
DROP TABLE IF EXISTS smartloc.grupa;
DROP SEQUENCE IF EXISTS smartloc.geofencing_id_seq;
DROP TABLE IF EXISTS smartloc.geofencing;
DROP TABLE IF EXISTS smartloc.wiadomosc;
DROP TABLE IF EXISTS smartloc.pozycja;
DROP TABLE IF EXISTS smartloc.kierowca_monitorowany;
DROP TABLE IF EXISTS smartloc.zlecenie_monitorowane;
DROP SCHEMA IF EXISTS smartloc;
--
-- Name: smartloc; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA smartloc;


SET search_path = smartloc, pg_catalog;

SET default_tablespace = '';

SET default_with_oids = false;

--
-- Name: zlecenie_monitorowane; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE zlecenie_monitorowane (
    nr_zlec_naszego integer NOT NULL,
    start timestamp without time zone,
    koniec timestamp without time zone DEFAULT '2038-01-19 03:14:07'::timestamp without time zone,
    status character(1) DEFAULT 'p'::bpchar
);


--
-- Name: kierowca_monitorowany; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE kierowca_monitorowany (
    telefon character varying NOT NULL,
    apk_aktywna public.status_apk_mobilnej DEFAULT 'brak_telefonu'::public.status_apk_mobilnej,
    liczba_sms_aktyw integer,
    czas_ost_sms_aktyw date,
    czas_wylaczenia timestamp without time zone DEFAULT '1970-01-01 00:00:00'::timestamp without time zone,
    czas_brakow_sms timestamp(0) without time zone DEFAULT '1900-01-01 00:00:00'::timestamp without time zone,
    czas_wysl_nieodebr timestamp(0) without time zone DEFAULT '1970-01-01 00:00:00'::timestamp without time zone
);


--
-- Name: pozycja; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE pozycja (
    id integer NOT NULL,
    samochod_id integer NOT NULL,
    x numeric(9,6),
    y numeric(9,6),
    c integer NOT NULL
);


--
-- Name: wiadomosc; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE wiadomosc (
    id integer NOT NULL,
    samochod_id integer,
    do_kierowcy smallint NOT NULL,
    nadawca character varying NOT NULL,
    n_poz integer,
    o_poz integer,
    c_poz integer,
    tresc character varying,
    zdjecie integer
);


--
-- Name: geofencing; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE geofencing (
    id integer NOT NULL,
    zlec_nr integer NOT NULL,
    x real NOT NULL,
    y real NOT NULL,
    promien integer NOT NULL
);


--
-- Name: geofencing_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE geofencing_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: geofencing_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE geofencing_id_seq OWNED BY geofencing.id;


--
-- Name: grupa; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE grupa (
    id smallint NOT NULL,
    nazwa character varying
);


--
-- Name: grupa_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE grupa_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: grupa_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE grupa_id_seq OWNED BY grupa.id;


--
-- Name: grupa_uprawnienie; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE grupa_uprawnienie (
    grupa_id smallint NOT NULL,
    uprawnienie_id smallint NOT NULL
);


--
-- Name: pozycja_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE pozycja_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: pozycja_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE pozycja_id_seq OWNED BY pozycja.id;


--
-- Name: sms_braki; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE sms_braki (
    id integer NOT NULL,
    telefon character varying NOT NULL,
    czas_nadania integer NOT NULL,
    nr_czesci smallint NOT NULL,
    n_powtorek smallint
);


--
-- Name: sms_braki_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE sms_braki_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sms_braki_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE sms_braki_id_seq OWNED BY sms_braki.id;


--
-- Name: uprawnienie; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE uprawnienie (
    id smallint NOT NULL,
    opis character varying
);


--
-- Name: uprawnienie_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE uprawnienie_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: uprawnienie_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE uprawnienie_id_seq OWNED BY uprawnienie.id;


--
-- Name: uzytkownik; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE uzytkownik (
    id smallint NOT NULL,
    imie character varying NOT NULL,
    nazwisko character varying NOT NULL,
    firma_id integer NOT NULL,
    login character varying NOT NULL,
    haslo character varying NOT NULL,
    mail character varying NOT NULL,
    grupa_id integer NOT NULL,
    jezyk character(2),
    kolor smallint
);


--
-- Name: uzytkownik_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE uzytkownik_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: uzytkownik_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE uzytkownik_id_seq OWNED BY uzytkownik.id;


--
-- Name: wiadomosc_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE wiadomosc_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: wiadomosc_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE wiadomosc_id_seq OWNED BY wiadomosc.id;


--
-- Name: zdjecie; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE zdjecie (
    id integer NOT NULL,
    plik character varying,
    nazwa_oryg character varying NOT NULL
);


--
-- Name: zdjecie_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE zdjecie_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: zdjecie_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE zdjecie_id_seq OWNED BY zdjecie.id;


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY geofencing ALTER COLUMN id SET DEFAULT nextval('geofencing_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY grupa ALTER COLUMN id SET DEFAULT nextval('grupa_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY pozycja ALTER COLUMN id SET DEFAULT nextval('pozycja_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY sms_braki ALTER COLUMN id SET DEFAULT nextval('sms_braki_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY uprawnienie ALTER COLUMN id SET DEFAULT nextval('uprawnienie_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY uzytkownik ALTER COLUMN id SET DEFAULT nextval('uzytkownik_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY wiadomosc ALTER COLUMN id SET DEFAULT nextval('wiadomosc_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY zdjecie ALTER COLUMN id SET DEFAULT nextval('zdjecie_id_seq'::regclass);


--
-- Name: geofencing_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY geofencing
    ADD CONSTRAINT geofencing_pkey PRIMARY KEY (id);


--
-- Name: grupa_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY grupa
    ADD CONSTRAINT grupa_pkey PRIMARY KEY (id);


--
-- Name: grupa_uprawnienia_pk; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY grupa_uprawnienie
    ADD CONSTRAINT grupa_uprawnienia_pk PRIMARY KEY (grupa_id, uprawnienie_id);


--
-- Name: kierowca_monitorowany_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY kierowca_monitorowany
    ADD CONSTRAINT kierowca_monitorowany_pkey PRIMARY KEY (telefon);


--
-- Name: pozycja_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY pozycja
    ADD CONSTRAINT pozycja_pkey PRIMARY KEY (id);


--
-- Name: sms_braki_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY sms_braki
    ADD CONSTRAINT sms_braki_pkey PRIMARY KEY (id);


--
-- Name: uprawnienie_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY uprawnienie
    ADD CONSTRAINT uprawnienie_pkey PRIMARY KEY (id);


--
-- Name: uzytkownik_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY uzytkownik
    ADD CONSTRAINT uzytkownik_pkey PRIMARY KEY (id);


--
-- Name: wiadomosc_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY wiadomosc
    ADD CONSTRAINT wiadomosc_pkey PRIMARY KEY (id);


--
-- Name: zdjecie_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY zdjecie
    ADD CONSTRAINT zdjecie_pkey PRIMARY KEY (id);


--
-- Name: zlecenie_monitorowane_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY zlecenie_monitorowane
    ADD CONSTRAINT zlecenie_monitorowane_pkey PRIMARY KEY (nr_zlec_naszego);


--
-- Name: grupa_uprawnienie_grupa_id_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY grupa_uprawnienie
    ADD CONSTRAINT grupa_uprawnienie_grupa_id_fkey FOREIGN KEY (grupa_id) REFERENCES grupa(id);


--
-- Name: grupa_uprawnienie_uprawnienie_id_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY grupa_uprawnienie
    ADD CONSTRAINT grupa_uprawnienie_uprawnienie_id_fkey FOREIGN KEY (uprawnienie_id) REFERENCES uprawnienie(id);


--
-- Name: uzytkownik_grupa_id_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY uzytkownik
    ADD CONSTRAINT uzytkownik_grupa_id_fkey FOREIGN KEY (grupa_id) REFERENCES grupa(id);


--
-- Name: wiadomosc_c_poz_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY wiadomosc
    ADD CONSTRAINT wiadomosc_c_poz_fkey FOREIGN KEY (c_poz) REFERENCES pozycja(id);


--
-- Name: wiadomosc_n_poz_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY wiadomosc
    ADD CONSTRAINT wiadomosc_n_poz_fkey FOREIGN KEY (n_poz) REFERENCES pozycja(id);


--
-- Name: wiadomosc_o_poz_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY wiadomosc
    ADD CONSTRAINT wiadomosc_o_poz_fkey FOREIGN KEY (o_poz) REFERENCES pozycja(id);


--
-- Name: wiadomosc_zdjecie_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY wiadomosc
    ADD CONSTRAINT wiadomosc_zdjecie_fkey FOREIGN KEY (zdjecie) REFERENCES zdjecie(id);


--
-- Name: smartloc; Type: ACL; Schema: -; Owner: -
--

REVOKE ALL ON SCHEMA smartloc FROM PUBLIC;
REVOKE ALL ON SCHEMA smartloc FROM pg;
GRANT ALL ON SCHEMA smartloc TO pg;


--
-- Name: zlecenie_monitorowane; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE zlecenie_monitorowane FROM PUBLIC;
REVOKE ALL ON TABLE zlecenie_monitorowane FROM postgres;
GRANT ALL ON TABLE zlecenie_monitorowane TO postgres;
GRANT ALL ON TABLE zlecenie_monitorowane TO pg;


--
-- Name: kierowca_monitorowany; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE kierowca_monitorowany FROM PUBLIC;
REVOKE ALL ON TABLE kierowca_monitorowany FROM postgres;
GRANT ALL ON TABLE kierowca_monitorowany TO postgres;
GRANT ALL ON TABLE kierowca_monitorowany TO pg;


--
-- Name: pozycja; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE pozycja FROM PUBLIC;
REVOKE ALL ON TABLE pozycja FROM postgres;
GRANT ALL ON TABLE pozycja TO postgres;
GRANT ALL ON TABLE pozycja TO pg;


--
-- Name: wiadomosc; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE wiadomosc FROM PUBLIC;
REVOKE ALL ON TABLE wiadomosc FROM postgres;
GRANT ALL ON TABLE wiadomosc TO postgres;
GRANT ALL ON TABLE wiadomosc TO pg;


--
-- Name: geofencing; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE geofencing FROM PUBLIC;
REVOKE ALL ON TABLE geofencing FROM postgres;
GRANT ALL ON TABLE geofencing TO postgres;
GRANT ALL ON TABLE geofencing TO pg;


--
-- Name: geofencing_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE geofencing_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE geofencing_id_seq FROM postgres;
GRANT ALL ON SEQUENCE geofencing_id_seq TO postgres;
GRANT ALL ON SEQUENCE geofencing_id_seq TO pg;


--
-- Name: grupa; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE grupa FROM PUBLIC;
REVOKE ALL ON TABLE grupa FROM postgres;
GRANT ALL ON TABLE grupa TO postgres;
GRANT ALL ON TABLE grupa TO pg;


--
-- Name: grupa_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE grupa_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE grupa_id_seq FROM postgres;
GRANT ALL ON SEQUENCE grupa_id_seq TO postgres;
GRANT ALL ON SEQUENCE grupa_id_seq TO pg;


--
-- Name: grupa_uprawnienie; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE grupa_uprawnienie FROM PUBLIC;
REVOKE ALL ON TABLE grupa_uprawnienie FROM postgres;
GRANT ALL ON TABLE grupa_uprawnienie TO postgres;
GRANT ALL ON TABLE grupa_uprawnienie TO pg;


--
-- Name: pozycja_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE pozycja_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE pozycja_id_seq FROM postgres;
GRANT ALL ON SEQUENCE pozycja_id_seq TO postgres;
GRANT ALL ON SEQUENCE pozycja_id_seq TO pg;


--
-- Name: sms_braki; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE sms_braki FROM PUBLIC;
REVOKE ALL ON TABLE sms_braki FROM postgres;
GRANT ALL ON TABLE sms_braki TO postgres;
GRANT ALL ON TABLE sms_braki TO pg;


--
-- Name: sms_braki_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE sms_braki_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE sms_braki_id_seq FROM postgres;
GRANT ALL ON SEQUENCE sms_braki_id_seq TO postgres;
GRANT ALL ON SEQUENCE sms_braki_id_seq TO pg;


--
-- Name: uprawnienie; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE uprawnienie FROM PUBLIC;
REVOKE ALL ON TABLE uprawnienie FROM postgres;
GRANT ALL ON TABLE uprawnienie TO postgres;
GRANT ALL ON TABLE uprawnienie TO pg;


--
-- Name: uprawnienie_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE uprawnienie_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE uprawnienie_id_seq FROM postgres;
GRANT ALL ON SEQUENCE uprawnienie_id_seq TO postgres;
GRANT ALL ON SEQUENCE uprawnienie_id_seq TO pg;


--
-- Name: uzytkownik; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE uzytkownik FROM PUBLIC;
REVOKE ALL ON TABLE uzytkownik FROM postgres;
GRANT ALL ON TABLE uzytkownik TO postgres;
GRANT ALL ON TABLE uzytkownik TO pg;


--
-- Name: uzytkownik_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE uzytkownik_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE uzytkownik_id_seq FROM postgres;
GRANT ALL ON SEQUENCE uzytkownik_id_seq TO postgres;
GRANT ALL ON SEQUENCE uzytkownik_id_seq TO pg;


--
-- Name: wiadomosc_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE wiadomosc_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE wiadomosc_id_seq FROM postgres;
GRANT ALL ON SEQUENCE wiadomosc_id_seq TO postgres;
GRANT ALL ON SEQUENCE wiadomosc_id_seq TO pg;


--
-- Name: zdjecie; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON TABLE zdjecie FROM PUBLIC;
REVOKE ALL ON TABLE zdjecie FROM postgres;
GRANT ALL ON TABLE zdjecie TO postgres;
GRANT ALL ON TABLE zdjecie TO pg;


--
-- Name: zdjecie_id_seq; Type: ACL; Schema: smartloc; Owner: -
--

REVOKE ALL ON SEQUENCE zdjecie_id_seq FROM PUBLIC;
REVOKE ALL ON SEQUENCE zdjecie_id_seq FROM postgres;
GRANT ALL ON SEQUENCE zdjecie_id_seq TO postgres;
GRANT ALL ON SEQUENCE zdjecie_id_seq TO pg;


--
-- PostgreSQL database dump complete
--

