// Formato colombiano para el dinero y las fechas (igual que Formato.java en la app Android).
// Las fechas llegan del servidor como texto AAAA-MM-DD.
// Autor: Fausto Rodrigo López Oviedo

const NOMBRES_MESES = [
    'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
    'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'
];

const MESES_CORTOS = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

const FORMATO_PESOS = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0
});

/** Ejemplo: 2746200 -> "$ 2.746.200" */
export function moneda(valor) {
    return FORMATO_PESOS.format(valor);
}

/** Ejemplo: "2026-11-01" -> "Noviembre 2026" */
export function nombrePeriodo(fechaInicio) {
    const [anio, mes] = fechaInicio.split('-');
    return `${NOMBRES_MESES[Number(mes) - 1]} ${anio}`;
}

/** Ejemplo: "2026-11-30" -> "30 nov 2026" */
export function fechaCorta(fecha) {
    const [anio, mes, dia] = fecha.split('-');
    return `${Number(dia)} ${MESES_CORTOS[Number(mes) - 1]} ${anio}`;
}
