"""Datos que se crean al registrar un usuario."""
from sqlalchemy.orm import Session

from .. import models

CATEGORIAS = [
    ("Salario", "INGRESO", "#27AE60"), ("Bonificaciones", "INGRESO", "#2ECC71"),
    ("Ventas", "INGRESO", "#1ABC9C"), ("Otros ingresos", "INGRESO", "#16A085"),
    ("Alimentación", "GASTO", "#E67E22"), ("Transporte", "GASTO", "#3498DB"),
    ("Educación", "GASTO", "#9B59B6"), ("Servicios públicos", "GASTO", "#F1C40F"),
    ("Entretenimiento", "GASTO", "#E91E63"), ("Salud", "GASTO", "#E74C3C"),
    ("Otros gastos", "GASTO", "#7F8C8D"),
]
REMITENTES = [("Banco A", "891333", True), ("Billetera B", "85432", True), ("Banco C", "87400", False)]


def crear_datos_iniciales(db: Session, uid: int):
    for nombre, tipo, color in CATEGORIAS:
        db.add(models.Categoria(usuario_id=uid, nombre=nombre, tipo=tipo, color=color,
                                descripcion=f"Categoría de {tipo.lower()}"))
    db.add(models.SmsConfig(usuario_id=uid, activa=False, modo="CONFIRMAR"))
    for nombre, remitente, activo in REMITENTES:
        db.add(models.Remitente(usuario_id=uid, nombre=nombre, remitente=remitente, activo=activo))
