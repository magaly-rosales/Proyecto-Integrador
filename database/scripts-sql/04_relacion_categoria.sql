BEGIN;

ALTER TABLE public.sena
ADD CONSTRAINT sena_id_categoria_fkey
FOREIGN KEY (id_categoria)
REFERENCES public.categoria(id_categoria)
ON DELETE SET NULL;

COMMIT;