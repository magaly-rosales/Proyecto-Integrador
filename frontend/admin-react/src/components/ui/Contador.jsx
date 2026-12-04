import { useEffect, useState } from 'react';

// Número que "sube" desde 0 hasta su valor al aparecer (respeta "reducir movimiento")
export default function Contador({ valor, duracion = 900, sufijo = '' }) {
    const numero = Number(valor);
    const valido = valor !== null && valor !== '' && Number.isFinite(numero);
    const decimales = valido ? (String(valor).split('.')[1] || '').length : 0;
    const [mostrado, setMostrado] = useState(0);

    useEffect(() => {
        if (!valido) return undefined;
        const reducir = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
        const total = reducir ? 0 : duracion;
        const inicio = performance.now();
        let cuadro;

        const paso = (ahora) => {
            const avance = total <= 0 ? 1 : Math.min((ahora - inicio) / total, 1);
            const suave = 1 - Math.pow(1 - avance, 3); // frena al llegar
            setMostrado(numero * suave);
            if (avance < 1) cuadro = requestAnimationFrame(paso);
        };
        cuadro = requestAnimationFrame(paso);
        return () => cancelAnimationFrame(cuadro);
    }, [numero, valido, duracion]);

    if (!valido) return <>{valor}{sufijo}</>;
    return <>{mostrado.toFixed(decimales)}{sufijo}</>;
}
