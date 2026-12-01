BEGIN;

ALTER TABLE public.registro_traduccion
DROP CONSTRAINT IF EXISTS registro_traduccion_id_sena_fkey;

ALTER TABLE public.registro_traduccion
ADD CONSTRAINT registro_traduccion_id_sena_fkey
FOREIGN KEY (id_sena)
REFERENCES public.sena(id_sena)
ON DELETE SET NULL;

COMMIT;
