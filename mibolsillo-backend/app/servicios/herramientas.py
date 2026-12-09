"""Herramientas que Bolsi puede usar. Todas consultan MySQL SOLO del usuario indicado."""
import unicodedata
from datetime import datetime

from sqlalchemy.orm import Session

from .. import models
from . import resumen as svc


def _sin_tildes(texto: str) -> str:
    return "".join(c for c in unicodedata.normalize("NFD", texto.lower())
                   if unicodedata.category(c) != "Mn").strip()


def _rango(periodo: str):
    p = (periodo or "MES").upper().replace("Ñ", "N")
    if p not in ("SEMANA", "MES", "ANIO"):
        p = "MES"
    _, ini, fin = svc.periodos(p, datetime.now())[-1]
    return p, ini, fin


def buscar_categoria(db: Session, uid: int, nombre: str, tipo: str | None = None):
    """Busca una categoría del usuario por nombre (sin importar mayúsculas ni tildes)."""
    q = db.query(models.Categoria).filter_by(usuario_id=uid)
    if tipo:
        q = q.filter_by(tipo=tipo)
    clave = _sin_tildes(nombre)
    for c in q.all():
        if _sin_tildes(c.nombre) == clave:
            return c
    return None


def consultar_resumen(db: Session, uid: int, periodo: str = "MES") -> dict:
    p, ini, fin = _rango(periodo)
    t = svc.totales(db, uid, ini, fin)
    todo = svc.totales(db, uid, None, None)
    return {"periodo": p, "ingresos": t["ingresos"], "gastos": t["gastos"],
            "balance_del_periodo": t["ingresos"] - t["gastos"],
            "saldo_total": todo["ingresos"] - todo["gastos"], "moneda": "COP"}


def gastos_por_categoria(db: Session, uid: int, periodo: str = "MES", categoria: str = "") -> dict:
    p, ini, fin = _rango(periodo)
    filas = svc.gastos_por_categoria(db, uid, ini, fin)
    if categoria:
        filas = [f for f in filas if _sin_tildes(f[0]) == _sin_tildes(categoria)]
        if not filas:
            return {"periodo": p, "categoria": categoria, "total": 0,
                    "nota": "Sin gastos en esa categoría en el periodo (o la categoría no existe)"}
    return {"periodo": p, "moneda": "COP",
            "gastos": [{"categoria": n, "total": t} for n, _, t in filas]}


def registrar_movimiento(db: Session, uid: int, tipo: str, monto: int, descripcion: str,
                         categoria: str) -> dict:
    tipo = (tipo or "").upper()
    if tipo not in ("INGRESO", "GASTO"):
        return {"ok": False, "error": "El tipo debe ser INGRESO o GASTO"}
    if not isinstance(monto, (int, float)) or monto <= 0:
        return {"ok": False, "error": "El monto debe ser mayor que cero"}
    descripcion = (descripcion or "").strip()[:100]
    if not descripcion:
        return {"ok": False, "error": "Falta la descripción"}
    cat = buscar_categoria(db, uid, categoria, tipo) or \
        buscar_categoria(db, uid, "Otros gastos" if tipo == "GASTO" else "Otros ingresos", tipo)
    if not cat:
        return {"ok": False, "error": "No existe una categoría adecuada"}
    m = models.Movimiento(usuario_id=uid, tipo=tipo, monto=int(monto), descripcion=descripcion,
                          fecha=datetime.now().replace(microsecond=0), categoria_id=cat.id,
                          origen="ASISTENTE")
    db.add(m)
    db.commit()
    return {"ok": True, "movimiento_id": m.id, "tipo": tipo, "monto": m.monto,
            "descripcion": descripcion, "categoria": cat.nombre}


def crear_meta(db: Session, uid: int, categoria: str, limite: int) -> dict:
    if not isinstance(limite, (int, float)) or limite <= 0:
        return {"ok": False, "error": "El límite debe ser mayor que cero"}
    cat = buscar_categoria(db, uid, categoria, "GASTO")
    if not cat:
        return {"ok": False, "error": f"No existe la categoría de gasto '{categoria}'"}
    meta = db.query(models.Meta).filter_by(usuario_id=uid, categoria_id=cat.id).first()
    if meta:  # si ya había meta, se actualiza el límite
        meta.limite = int(limite)
    else:
        db.add(models.Meta(usuario_id=uid, categoria_id=cat.id, limite=int(limite)))
    db.commit()
    return {"ok": True, "categoria": cat.nombre, "limite": int(limite)}


def consultar_metas(db: Session, uid: int) -> dict:
    return {"metas": [{"categoria": m["categoria_nombre"], "limite": m["limite"],
                       "gastado_este_mes": m["gastado"], "porcentaje": m["porcentaje"]}
                      for m in svc.metas_con_gasto(db, uid)]}
