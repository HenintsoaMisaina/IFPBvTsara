create sequence communes_seq start with 1 increment by 1 nocache;
create sequence prix_seq start with 1 increment by 1 nocache;
create sequence revetements_seq start with 1 increment by 1 nocache;
create sequence batiments_seq start with 1 increment by 1 nocache;
create sequence niveaux_seq start with 1 increment by 1 nocache;
create sequence impositions_seq start with 1 increment by 1 nocache;
create sequence impositions_valide_seq start with 1 increment by 1 nocache;
create sequence impositions_invalide_seq start with 1 increment by 1 nocache;

create table communes (
   id  number primary key not null,
   nom varchar(50) not null
);

create table prix (
   id         number primary key not null,
   prix       decimal(10,3) not null,
   debut_date date not null,
   fin_date   date,
   constraint chk_prix_positif check ( prix > 0 ),
   constraint chk_prix_dates
      check ( fin_date is null
          or fin_date >= debut_date )
);

create table revetements (
   id          number primary key,
   nom         varchar(10) not null,
   coefficient decimal(2,1) not null,
   constraint uq_revetements_nom unique ( nom ),
   constraint chk_revetements_coef check ( coefficient > 0 )
);

create table batiments (
   id         number primary key not null,
   logement   varchar2(50) not null,
   latitude   varchar2(30) not null,
   longitude  varchar2(30) not null,
   commune_id number,
   constraint fk_batiments_commune foreign key ( commune_id )
      references communes ( id )
);

create table niveaux (
   id            number primary key,
   surface       decimal(10,3),
   revetement_id number,
   batiment_id   number,
   constraint fk_niveaux_revetement foreign key ( revetement_id )
      references revetements ( id ),
   constraint fk_niveaux_batiment foreign key ( batiment_id )
      references batiments ( id )
         on delete cascade,
   constraint chk_niveaux_surface check ( surface > 0 )
);

create table impositions (
   id         number primary key,
   debut_date date not null,
   fin_date   date not null,
   impot      decimal(10,3) not null,
   commune_id number not null,
   constraint fk_impositions_commune foreign key ( commune_id )
      references communes ( id )
);

create table impositions_valide (
   id            number primary key,
   imposition_id number not null,
   constraint fk_imp_val_id foreign key ( imposition_id )
      references impositions ( id )
);


create table impositions_invalide (
   id            number primary key,
   imposition_id number not null,
   constraint fk_imp_inval_id foreign key ( imposition_id )
      references impositions ( id )
);


create or replace trigger trg_communes_bi before
   insert on communes
   for each row
   when ( new.id is null )
begin
   select communes_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_prix_bi before
   insert on prix
   for each row
   when ( new.id is null )
begin
   select prix_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_revetements_bi before
   insert on revetements
   for each row
   when ( new.id is null )
begin
   select revetements_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_batiments_bi before
   insert on batiments
   for each row
   when ( new.id is null )
begin
   select batiments_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_niveaux_bi before
   insert on niveaux
   for each row
   when ( new.id is null )
begin
   select niveaux_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_impositions_bi before
   insert on impositions
   for each row
   when ( new.id is null )
begin
   select impositions_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_impositions_valide_bi before
   insert on impositions_valide
   for each row
   when ( new.id is null )
begin
   select impositions_valide_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace trigger trg_impositions_invalide_bi before
   insert on impositions_invalide
   for each row
   when ( new.id is null )
begin
   select impositions_invalide_seq.nextval
     into :new.id
     from dual;
end;
/

create or replace view v_prix_valide as
   select *
     from prix
    where fin_date is null;

create or replace view v_impots_par_niveaux as
   select niv.id as id,
          niv.surface as surface,
          niv.revetement_id as revetement_id,
          rev.nom as type_revetement,
          niv.batiment_id as batiment_id,
          rev.coefficient as coefficient,
          vp.prix as prix_unitaire
     from niveaux niv
     left join revetements rev
   on niv.revetement_id = rev.id
    cross join v_prix_valide vp
    order by niv.id;

create or replace view v_impots_par_niveaux_2 as
   select niv.id as id,
          niv.surface as surface,
          niv.revetement_id as revetement_id,
          niv.batiment_id as batiment_id,
          rev.coefficient as coefficient,
          vp.prix as prix_unitaire,
          ( vp.prix * rev.coefficient * niv.surface ) as impot
     from niveaux niv
     left join revetements rev
   on niv.revetement_id = rev.id
    cross join v_prix_valide vp
    order by niv.id;

select surface,
       coefficient,
       prix_unitaire
  from v_impots_par_niveaux
 where id = 1;

select id,
       surface,
       revetement_id,
       batiment_id,
       coefficient,
       prix_unitaire
  from v_impots_par_niveaux;

create or replace view v_impots_par_batiments_2 as
   select bat.id as batiment_id,
          sum(vin2.impot) as impot,
          bat.commune_id as commune_id
     from batiments bat
     left join v_impots_par_niveaux_2 vin2
   on bat.id = vin2.batiment_id
    group by bat.id,
             bat.commune_id
    order by bat.id;

select commune_id,
       sum(impot)
  from v_impots_par_batiments_2 vipb2
 group by commune_id
 order by commune_id asc;


select *
  from impositions
 order by id;

delete from impositions_valide;
delete from impositions_invalide;
delete from impositions;

select *
  from impositions_valide;
select *
  from impositions_invalide;



create or replace view v_imp_val as
   select iv.imposition_id as imposition_id,
          imp.debut_date as debut_date,
          imp.fin_date as fin_date,
          imp.commune_id as commune_id,
          imp.impot as impot
     from impositions_valide iv
     left join impositions imp
   on imp.id = iv.imposition_id;

create or replace view v_imp_inval as
   select iiv.imposition_id as imposition_id,
          imp.debut_date as debut_date,
          imp.fin_date as fin_date,
          imp.commune_id as commune_id,
          imp.impot as impot
     from impositions_invalide iiv
     left join impositions imp
   on imp.id = iiv.imposition_id;

create or replace view v_imposition_attente as
   select imp.*
     from impositions imp
    where imp.id not in (
      select imposition_id
        from v_imp_val
       where imposition_id is not null
   )
      and imp.id not in (
      select imposition_id
        from v_imp_inval
       where imposition_id is not null
   );

commit;

select *
  from v_imposition_attente;

select * from v_imp_inval;
select * from v_imp_val;
