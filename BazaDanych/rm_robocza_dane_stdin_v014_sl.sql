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

--
-- Data for Name: geofencing; Type: TABLE DATA; Schema: smartloc; Owner: -
--

SET SESSION AUTHORIZATION DEFAULT;

ALTER TABLE geofencing DISABLE TRIGGER ALL;

COPY geofencing (id, zlec_nr, x, y, promien) FROM stdin;
\.


ALTER TABLE geofencing ENABLE TRIGGER ALL;

--
-- Name: geofencing_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('geofencing_id_seq', 1, false);


--
-- Data for Name: grupa; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE grupa DISABLE TRIGGER ALL;

COPY grupa (id, nazwa) FROM stdin;
\.


ALTER TABLE grupa ENABLE TRIGGER ALL;

--
-- Name: grupa_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('grupa_id_seq', 1, false);


--
-- Data for Name: uprawnienie; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE uprawnienie DISABLE TRIGGER ALL;

COPY uprawnienie (id, opis) FROM stdin;
\.


ALTER TABLE uprawnienie ENABLE TRIGGER ALL;

--
-- Data for Name: grupa_uprawnienia; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE grupa_uprawnienia DISABLE TRIGGER ALL;

COPY grupa_uprawnienia (id, grupa, uprawnienie_id) FROM stdin;
\.


ALTER TABLE grupa_uprawnienia ENABLE TRIGGER ALL;

--
-- Name: grupa_uprawnienia_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('grupa_uprawnienia_id_seq', 1, false);


--
-- Data for Name: kierowca_monitorowany; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE kierowca_monitorowany DISABLE TRIGGER ALL;

COPY kierowca_monitorowany (telefon, apk_aktywna, liczba_sms_aktyw, czas_ost_sms_aktyw) FROM stdin;
\.


ALTER TABLE kierowca_monitorowany ENABLE TRIGGER ALL;

--
-- Data for Name: pozycja; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE pozycja DISABLE TRIGGER ALL;

COPY pozycja (id, samochod_id, x, y, t) FROM stdin;
\.


ALTER TABLE pozycja ENABLE TRIGGER ALL;

--
-- Name: pozycja_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('pozycja_id_seq', 1, false);


--
-- Name: uprawnienie_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('uprawnienie_id_seq', 1, false);


--
-- Data for Name: uzytkownik; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE uzytkownik DISABLE TRIGGER ALL;

COPY uzytkownik (id, email, haslo, grupa) FROM stdin;
\.


ALTER TABLE uzytkownik ENABLE TRIGGER ALL;

--
-- Name: uzytkownik_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('uzytkownik_id_seq', 1, false);


--
-- Data for Name: zdjecie; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE zdjecie DISABLE TRIGGER ALL;

COPY zdjecie (id, nazwa_pliku) FROM stdin;
\.


ALTER TABLE zdjecie ENABLE TRIGGER ALL;

--
-- Data for Name: wiadomosc; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE wiadomosc DISABLE TRIGGER ALL;

COPY wiadomosc (id, samochod_id, kierunek, nadawca, n_poz, o_poz, c_poz, tresc, zdjecie) FROM stdin;
\.


ALTER TABLE wiadomosc ENABLE TRIGGER ALL;

--
-- Name: wiadomosc_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('wiadomosc_id_seq', 1, false);


--
-- Name: zdjecie_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('zdjecie_id_seq', 1, false);


--
-- PostgreSQL database dump complete
--

