--
-- PostgreSQL database dump
--

\restrict IrmydJaHh7VumlzxjVaqZHC1HSCRqcC4tccOcqILPBJtCu3t7OMlQYbafoYUVSd

-- Dumped from database version 18.3
-- Dumped by pg_dump version 18.3

-- Started on 2026-11-07 20:42:17

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 219 (class 1259 OID 16870)
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    email character varying(255) NOT NULL,
    first_name character varying(100) NOT NULL,
    surname character varying(100) NOT NULL,
    phone character varying(20) NOT NULL,
    password_hash character varying(255) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 5008 (class 0 OID 16870)
-- Dependencies: 219
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, email, first_name, surname, phone, password_hash, created_at) FROM stdin;
42213bb3-53fe-423d-95fc-444caf1778ac	ivan.test.2026@example.com	Ivan	Ivanov	+79990000001	$2a$10$BQ1dtXlYFO.3Y4WM6YwBEezcty/CMe.GTkqXPMiBkGedYFSTaRpgC	2026-11-02 23:53:04.997508
29081e7b-ce28-4811-bb23-ec8496f161d5	shopapi.test@example.com	Ivan	Petrov	+79990000002	$2a$10$Hd/vOjftO0k1BAFFKFn7UeDHEf3Z7UqbLL0Rq9qFXgWRpyXFGPKQi	2026-11-03 00:24:08.171456
67c078fd-9030-4b63-ae6f-ade8590f2a6c	shopapi.test2@example.com	Gul	DeadInside	+79990000003	$2a$10$OmBjAEZtAupOYLjJpBdkkuaoaidBVrsbx5W5KwsnQMnstMCYn/yui	2026-11-03 20:51:44.917274
3f28d017-e2a3-41d6-a8c7-ee8fa24ce22a	test@example.com	Test	User	+79990000000	$2a$10$9MfzFzzahuMuLgE6Pn3wdueDVqgd29BaPFeLi8/36IkB1yMfKCsMe	2026-11-02 15:47:59.277655
edb65e75-cd68-4298-865a-ef6572a2357f	shopapi.test3@example.com	Name	Surname	+123456789	$2a$10$Kw0BhHrjTWIri0ZMlQ7.vOuuAXBVSnhM0jykrR.7HT2cG8dEplisK	2026-11-07 02:31:30.736345
\.


--
-- TOC entry 4858 (class 2606 OID 16887)
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- TOC entry 4860 (class 2606 OID 16885)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


-- Completed on 2026-11-07 20:42:18

--
-- PostgreSQL database dump complete
--

\unrestrict IrmydJaHh7VumlzxjVaqZHC1HSCRqcC4tccOcqILPBJtCu3t7OMlQYbafoYUVSd

