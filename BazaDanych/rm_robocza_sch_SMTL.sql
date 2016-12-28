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
ALTER TABLE IF EXISTS ONLY smartloc.uzytkownik DROP CONSTRAINT IF EXISTS uzytkownik_grupa_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa_uprawnienia DROP CONSTRAINT IF EXISTS grupa_uprawnienia_uprawnienie_id_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa_uprawnienia DROP CONSTRAINT IF EXISTS grupa_uprawnienia_grupa_fkey;
ALTER TABLE IF EXISTS ONLY smartloc.zlecenie_monitorowane DROP CONSTRAINT IF EXISTS zlecenie_monitorowane_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.zdjecie DROP CONSTRAINT IF EXISTS zdjecie_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.wiadomosc DROP CONSTRAINT IF EXISTS wiadomosc_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.uzytkownik DROP CONSTRAINT IF EXISTS uzytkownik_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.uprawnienie DROP CONSTRAINT IF EXISTS uprawnienie_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.pozycja DROP CONSTRAINT IF EXISTS pozycja_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.kierowca_monitorowany DROP CONSTRAINT IF EXISTS kierowca_monitorowany_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa_uprawnienia DROP CONSTRAINT IF EXISTS grupa_uprawnienia_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.grupa DROP CONSTRAINT IF EXISTS grupa_pkey;
ALTER TABLE IF EXISTS ONLY smartloc.geofencing DROP CONSTRAINT IF EXISTS geofencing_pkey;
ALTER TABLE IF EXISTS smartloc.zdjecie ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.wiadomosc ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.uzytkownik ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.uprawnienie ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.pozycja ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.grupa_uprawnienia ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.grupa ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS smartloc.geofencing ALTER COLUMN id DROP DEFAULT;
DROP SEQUENCE IF EXISTS smartloc.zdjecie_id_seq;
DROP TABLE IF EXISTS smartloc.zdjecie;
DROP SEQUENCE IF EXISTS smartloc.wiadomosc_id_seq;
DROP SEQUENCE IF EXISTS smartloc.uzytkownik_id_seq;
DROP TABLE IF EXISTS smartloc.uzytkownik;
DROP SEQUENCE IF EXISTS smartloc.uprawnienie_id_seq;
DROP TABLE IF EXISTS smartloc.uprawnienie;
DROP SEQUENCE IF EXISTS smartloc.pozycja_id_seq;
DROP SEQUENCE IF EXISTS smartloc.grupa_uprawnienia_id_seq;
DROP TABLE IF EXISTS smartloc.grupa_uprawnienia;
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
    czas_wylaczenia timestamp without time zone DEFAULT '1970-01-01 00:00:00'::timestamp without time zone
);


--
-- Name: pozycja; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE pozycja (
    id integer NOT NULL,
    samochod_id integer NOT NULL,
    x numeric(9,6) NOT NULL,
    y numeric(9,6) NOT NULL,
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
    id integer NOT NULL,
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
-- Name: grupa_uprawnienia; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE grupa_uprawnienia (
    id integer NOT NULL,
    grupa integer,
    uprawnienie_id integer
);


--
-- Name: grupa_uprawnienia_id_seq; Type: SEQUENCE; Schema: smartloc; Owner: -
--

CREATE SEQUENCE grupa_uprawnienia_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: grupa_uprawnienia_id_seq; Type: SEQUENCE OWNED BY; Schema: smartloc; Owner: -
--

ALTER SEQUENCE grupa_uprawnienia_id_seq OWNED BY grupa_uprawnienia.id;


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
-- Name: uprawnienie; Type: TABLE; Schema: smartloc; Owner: -; Tablespace: 
--

CREATE TABLE uprawnienie (
    id integer NOT NULL,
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
    email character varying NOT NULL,
    haslo character varying NOT NULL,
    grupa integer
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
    nazwa_pliku character varying NOT NULL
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

ALTER TABLE ONLY grupa_uprawnienia ALTER COLUMN id SET DEFAULT nextval('grupa_uprawnienia_id_seq'::regclass);


--
-- Name: id; Type: DEFAULT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY pozycja ALTER COLUMN id SET DEFAULT nextval('pozycja_id_seq'::regclass);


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
-- Name: grupa_uprawnienia_pkey; Type: CONSTRAINT; Schema: smartloc; Owner: -; Tablespace: 
--

ALTER TABLE ONLY grupa_uprawnienia
    ADD CONSTRAINT grupa_uprawnienia_pkey PRIMARY KEY (id);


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
-- Name: grupa_uprawnienia_grupa_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY grupa_uprawnienia
    ADD CONSTRAINT grupa_uprawnienia_grupa_fkey FOREIGN KEY (grupa) REFERENCES grupa(id);


--
-- Name: grupa_uprawnienia_uprawnienie_id_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY grupa_uprawnienia
    ADD CONSTRAINT grupa_uprawnienia_uprawnienie_id_fkey FOREIGN KEY (uprawnienie_id) REFERENCES uprawnienie(id);


--
-- Name: uzytkownik_grupa_fkey; Type: FK CONSTRAINT; Schema: smartloc; Owner: -
--

ALTER TABLE ONLY uzytkownik
    ADD CONSTRAINT uzytkownik_grupa_fkey FOREIGN KEY (grupa) REFERENCES grupa(id);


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
-- PostgreSQL database dump complete
--

