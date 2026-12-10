"""Sugerencia de categoría para un comercio detectado por SMS."""
from sqlalchemy.orm import Session

from .. import models

# palabra clave -> categoría (se revisan en este orden)
PALABRAS = [
    (("supermercado", "mercado", "restaurante", "almuerzo", "tienda", "panaderia", "panadería"), "Alimentación"),
    (("taxi", "uber", "transporte", "bus", "gasolina"), "Transporte"),
    (("netflix", "cine", "spotify"), "Entretenimiento"),
    (("farmacia", "droguería", "drogueria"), "Salud"),
    (("colegio", "universidad", "libro"), "Educación"),
    (("energía", "energia", "agua", "gas", "internet"), "Servicios públicos"),
]


def normalizar(comercio: str) -> str:
    return " ".join(comercio.lower().split())


def sugerir_categoria(db: Session, uid: int, comercio: str) -> models.Categoria | None:
    """1) regla guardada del usuario, 2) palabras clave, 3) 'Otros gastos'."""
    clave = normalizar(comercio)
    regla = db.query(models.ReglaComercio).filter_by(usuario_id=uid, comercio=clave).first()
    if regla:
        return db.get(models.Categoria, regla.categoria_id)
    nombre = "Otros gastos"
    for palabras, cat in PALABRAS:
        if any(p in clave for p in palabras):
            nombre = cat
            break
    return db.query(models.Categoria).filter_by(usuario_id=uid, tipo="GASTO", nombre=nombre).first()
