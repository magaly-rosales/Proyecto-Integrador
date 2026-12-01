BEGIN;

ALTER TABLE public.registro_traduccion
ADD COLUMN id_usuario INT;

ALTER TABLE public.registro_traduccion
ADD CONSTRAINT registro_traduccion_id_usuario_fkey
FOREIGN KEY (id_usuario)
REFERENCES public.usuario(id_usuario)
ON DELETE SET NULL;

COMMIT;
