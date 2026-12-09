"""Cálculos de saldo, reportes por periodo y metas."""
from datetime import datetime, timedelta

from sqlalchemy import func
from sqlalchemy.orm import Session

from .. import models

MESES = ["Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio",
         "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"]
MESES_CORTOS = ["Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"]


def inicio_mes(f: datetime) -> datetime:
    return datetime(f.year, f.month, 1)


def mes_siguiente(f: datetime) -> datetime:
    return datetime(f.year + (f.month == 12), f.month % 12 + 1, 1)


def nombre_mes(f: datetime) -> str:
    return f"{MESES[f.month - 1]} {f.year}"


def totales(db: Session, uid: int, ini: datetime | None, fin: datetime | None) -> dict:
    """Suma de ingresos y gastos entre ini (incluido) y fin (excluido)."""
    q = db.query(models.Movimiento.tipo, func.coalesce(func.sum(models.Movimiento.monto), 0)) \
        .filter(models.Movimiento.usuario_id == uid)
    if ini:
        q = q.filter(models.Movimiento.fecha >= ini)
    if fin:
        q = q.filter(models.Movimiento.fecha < fin)
    r = {t: int(s) for t, s in q.group_by(models.Movimiento.tipo).all()}
    return {"ingresos": r.get("INGRESO", 0), "gastos": r.get("GASTO", 0)}


def gastos_por_categoria(db: Session, uid: int, ini: datetime | None, fin: datetime | None):
    """Lista de (nombre, color, total) de gastos, de mayor a menor."""
    q = db.query(models.Categoria.nombre, models.Categoria.color,
                 func.sum(models.Movimiento.monto)) \
        .join(models.Movimiento, models.Movimiento.categoria_id == models.Categoria.id) \
        .filter(models.Movimiento.usuario_id == uid, models.Movimiento.tipo == "GASTO")
    if ini:
        q = q.filter(models.Movimiento.fecha >= ini)
    if fin:
        q = q.filter(models.Movimiento.fecha < fin)
    filas = q.group_by(models.Categoria.id, models.Categoria.nombre, models.Categoria.color).all()
    return sorted(((n, c, int(t)) for n, c, t in filas), key=lambda x: -x[2])


def periodos(periodo: str, hoy: datetime):
    """Los 4 últimos periodos [(etiqueta, inicio, fin)], del más viejo al actual."""
    lista = []
    if periodo == "SEMANA":
        lunes = datetime(hoy.year, hoy.month, hoy.day) - timedelta(days=hoy.weekday())
        for i in range(3, -1, -1):
            ini = lunes - timedelta(weeks=i)
            lista.append((f"Sem {4 - i}", ini, ini + timedelta(weeks=1)))
    elif periodo == "MES":
        ini = inicio_mes(hoy)
        for _ in range(4):
            lista.insert(0, (MESES_CORTOS[ini.month - 1], ini, mes_siguiente(ini)))
            ini = inicio_mes(ini - timedelta(days=1))
    else:  # ANIO
        for i in range(3, -1, -1):
            a = hoy.year - i
            lista.append((str(a), datetime(a, 1, 1), datetime(a + 1, 1, 1)))
    return lista


def reporte(db: Session, uid: int, periodo: str, hoy: datetime | None = None) -> dict:
    hoy = hoy or datetime.now()
    pers = periodos(periodo, hoy)
    barras = []
    for etiqueta, ini, fin in pers:
        t = totales(db, uid, ini, fin)
        barras.append({"etiqueta": etiqueta, **t})
    _, ini, fin = pers[-1]
    actual = totales(db, uid, ini, fin)
    cats = gastos_por_categoria(db, uid, ini, fin)
    suma = sum(t for _, _, t in cats) or 1
    return {
        "ingresos": actual["ingresos"], "gastos": actual["gastos"],
        "saldo": actual["ingresos"] - actual["gastos"],
        "barras": barras,
        "por_categoria": [{"categoria": n, "color": c, "total": t,
                           "porcentaje": round(t * 100 / suma)} for n, c, t in cats],
    }


def metas_con_gasto(db: Session, uid: int, hoy: datetime | None = None) -> list[dict]:
    """Metas del usuario con lo gastado en el mes actual."""
    hoy = hoy or datetime.now()
    ini, fin = inicio_mes(hoy), mes_siguiente(hoy)
    gastado = {n: t for n, _, t in gastos_por_categoria(db, uid, ini, fin)}
    salida = []
    for m in db.query(models.Meta).filter_by(usuario_id=uid).order_by(models.Meta.id).all():
        g = gastado.get(m.categoria.nombre, 0)
        salida.append({"id": m.id, "categoria_id": m.categoria_id,
                       "categoria_nombre": m.categoria.nombre, "limite": m.limite,
                       "gastado": g, "porcentaje": g * 100 // m.limite})
    return salida


def alertas(db: Session, uid: int, hoy: datetime | None = None) -> list[str]:
    """Textos para metas cuyo gasto del mes llegó al 80 % o más."""
    textos = []
    for m in metas_con_gasto(db, uid, hoy):
        if m["porcentaje"] >= 100:
            textos.append(f"Superaste tu meta de {m['categoria_nombre']}: llevas {m['porcentaje']} % del límite")
        elif m["porcentaje"] >= 80:
            textos.append(f"Llevas {m['porcentaje']} % de tu meta de {m['categoria_nombre']}")
    return textos
