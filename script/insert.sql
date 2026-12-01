-- Revêtements
insert into revetements (nom, coefficient) values ('bois', 0.6);
insert into revetements (nom, coefficient) values ('brique', 0.8);
insert into revetements (nom, coefficient) values ('parpaing', 0.9);

-- Historique des prix (3 mois chacun, dernier à fin_date = NULL)
insert into prix (prix, debut_date, fin_date)
values (2500.000, date '2026-02-28', add_months(date '2026-02-28', 3));

insert into prix (prix, debut_date, fin_date)
values (2800.000, date '2026-05-28', add_months(date '2026-05-28', 3));

insert into prix (prix, debut_date, fin_date)
values (3100.000, date '2026-08-28', add_months(date '2026-08-28', 3));

insert into prix (prix, debut_date, fin_date)
values (3500.000, date '2026-11-28', null);

-- Communes
insert into communes (nom) values ('Ampitatafika');
insert into communes (nom) values ('Antananarivo Renivohitra');
insert into communes (nom) values ('Sabotsy Namehana');
insert into communes (nom) values ('Tanjombato');

-- Bâtiments
insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 1', '-18.91331', '47.52604', 2);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Parking 2', '-18.85421', '47.57182', 3);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 3', '-18.915431', '47.526641', 2);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 4', '-18.94812', '47.48935', 1);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 5', '-18.919055', '47.526941', 2);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 6', '-18.920963', '47.520568', 2);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 7', '-18.96241', '47.51592', 4);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Parking 8', '-18.90784', '47.53419', 2);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 9', '-18.921074', '47.522135', 2);

insert into batiments (logement, latitude, longitude, commune_id)
values ('Maison 10', '-18.918588', '47.525064', 2);

-- Niveaux (revêtements mixtes)
insert into niveaux (surface, revetement_id, batiment_id) values (45.00, 2, 1);
insert into niveaux (surface, revetement_id, batiment_id) values (45.00, 1, 1);

insert into niveaux (surface, revetement_id, batiment_id) values (100.00, 3, 2);

insert into niveaux (surface, revetement_id, batiment_id) values (120.00, 3, 3);
insert into niveaux (surface, revetement_id, batiment_id) values (60.00, 1, 3);

insert into niveaux (surface, revetement_id, batiment_id) values (55.00, 1, 4);

insert into niveaux (surface, revetement_id, batiment_id) values (70.00, 2, 5);

insert into niveaux (surface, revetement_id, batiment_id) values (100.00, 3, 6);
insert into niveaux (surface, revetement_id, batiment_id) values (100.00, 2, 6);
insert into niveaux (surface, revetement_id, batiment_id) values (80.00, 1, 6);

insert into niveaux (surface, revetement_id, batiment_id) values (40.00, 1, 7);

insert into niveaux (surface, revetement_id, batiment_id) values (88.00, 3, 8);

insert into niveaux (surface, revetement_id, batiment_id) values (90.00, 2, 9);
insert into niveaux (surface, revetement_id, batiment_id) values (80.00, 2, 9);
insert into niveaux (surface, revetement_id, batiment_id) values (30.00, 1, 9);

insert into niveaux (surface, revetement_id, batiment_id) values (200.00, 3, 10);
insert into niveaux (surface, revetement_id, batiment_id) values (180.00, 2, 10);
insert into niveaux (surface, revetement_id, batiment_id) values (170.00, 2, 10);
insert into niveaux (surface, revetement_id, batiment_id) values (100.00, 1, 10);

commit;