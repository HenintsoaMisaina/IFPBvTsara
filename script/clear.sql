drop trigger trg_communes_bi;
drop trigger trg_prix_bi;
drop trigger trg_revetements_bi;
drop trigger trg_batiments_bi;
drop trigger trg_niveaux_bi;
drop trigger trg_impositions_bi;
drop trigger trg_impositions_valide_bi;
drop trigger trg_impositions_invalide_bi;

drop table niveaux cascade constraints;
drop table batiments cascade constraints;
drop table revetements cascade constraints;
drop table prix cascade constraints;
drop table communes cascade constraints;
drop table impositions cascade constraints;
drop table impositions_valide cascade constraints;
drop table impositions_invalide cascade constraints;

drop sequence niveaux_seq;
drop sequence batiments_seq;
drop sequence revetements_seq;
drop sequence prix_seq;
drop sequence communes_seq;
drop sequence impositions_seq;
drop sequence impositions_valide_seq;
drop sequence impositions_invalide_seq;
