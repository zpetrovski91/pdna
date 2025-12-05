-- DROP FUNCTION pdna.getcodelabel(text, text);

CREATE OR REPLACE FUNCTION pdna.getcodelabel(text, text)
 RETURNS text
 LANGUAGE sql
 IMMUTABLE STRICT
AS $function$
select label_code from pdna.vsvarog_codes where now() between dt_insert and dt_delete and code_value = $1 and parent_code_value = $2;
$function$
;

-- DROP FUNCTION pdna.getlabel(text, text);

CREATE OR REPLACE FUNCTION pdna.getlabel(text, text)
 RETURNS text
 LANGUAGE sql
 IMMUTABLE STRICT
AS $function$
select label_text from pdna.vsvarog_labels where now() between dt_insert and dt_delete and label_code = $1 and locale_id= $2;
$function$
;

-- DROP FUNCTION pdna.getavailablesubsectors(numeric);

CREATE OR REPLACE FUNCTION pdna.getavailablesubsectors(numeric)
 RETURNS text
 LANGUAGE sql
 IMMUTABLE STRICT
AS $function$
select string_agg(distinct vi.subsector,',')  from vdl_indicators vi 
where now() < vi.dt_delete 
and vi.calc_number = $1
$function$
;

-- DROP FUNCTION pdna.getavailablecategories(numeric);

CREATE OR REPLACE FUNCTION pdna.getavailablecategories(numeric)
 RETURNS text
 LANGUAGE sql
 IMMUTABLE STRICT
AS $function$
select string_agg(distinct vi.category,',')  from vdl_indicators vi 
where now() < vi.dt_delete 
and vi.calc_number = $1
$function$
;