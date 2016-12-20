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



ALTER TABLE geofencing ENABLE TRIGGER ALL;

--
-- Name: geofencing_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('geofencing_id_seq', 1, false);


--
-- Data for Name: grupa; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE grupa DISABLE TRIGGER ALL;



ALTER TABLE grupa ENABLE TRIGGER ALL;

--
-- Name: grupa_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('grupa_id_seq', 1, false);


--
-- Data for Name: uprawnienie; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE uprawnienie DISABLE TRIGGER ALL;



ALTER TABLE uprawnienie ENABLE TRIGGER ALL;

--
-- Data for Name: grupa_uprawnienia; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE grupa_uprawnienia DISABLE TRIGGER ALL;



ALTER TABLE grupa_uprawnienia ENABLE TRIGGER ALL;

--
-- Name: grupa_uprawnienia_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('grupa_uprawnienia_id_seq', 1, false);


--
-- Data for Name: kierowca_monitorowany; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE kierowca_monitorowany DISABLE TRIGGER ALL;



ALTER TABLE kierowca_monitorowany ENABLE TRIGGER ALL;

--
-- Data for Name: pozycja; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE pozycja DISABLE TRIGGER ALL;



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



ALTER TABLE uzytkownik ENABLE TRIGGER ALL;

--
-- Name: uzytkownik_id_seq; Type: SEQUENCE SET; Schema: smartloc; Owner: -
--

SELECT pg_catalog.setval('uzytkownik_id_seq', 1, false);


--
-- Data for Name: zdjecie; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE zdjecie DISABLE TRIGGER ALL;



ALTER TABLE zdjecie ENABLE TRIGGER ALL;

--
-- Data for Name: wiadomosc; Type: TABLE DATA; Schema: smartloc; Owner: -
--

ALTER TABLE wiadomosc DISABLE TRIGGER ALL;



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

