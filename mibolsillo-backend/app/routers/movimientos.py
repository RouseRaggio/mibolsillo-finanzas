"""CRUD de movimientos."""
from datetime import datetime

from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db
from ..servicios.resumen import inicio_mes, mes_siguiente
from .categorias import obtener as obtener_categoria

router = APIRouter(prefix="/movimientos", tags=["movimientos"])


def validar_categoria(db: Session, uid: int, categoria_id: int, tipo: str) -> models.Categoria:
    """La categoría debe ser del usuario y del mismo tipo que el movimiento."""
    c = obtener_categoria(db, uid, categoria_id)
    if c.tipo != tipo:
        raise HTTPException(400, "La categoría no corresponde al tipo del movimiento")
    return c


def obtener(db: Session, uid: int, mid: int) -> models.Movimiento:
    m = db.query(models.Movimiento).filter_by(id=mid, usuario_id=uid).first()
    if not m:
        raise HTTPException(404, "Movimiento no encontrado")
    return m


@router.get("", response_model=list[schemas.MovimientoOut])
def listar(tipo: str | None = None, buscar: str | None = None, mes: str | None = None,
           u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    q = db.query(models.Movimiento).filter_by(usuario_id=u.id)
    if tipo:
        if tipo not in schemas.TIPOS:
            raise HTTPException(400, "El tipo debe ser INGRESO o GASTO")
        q = q.filter_by(tipo=tipo)
    if buscar:
        q = q.filter(models.Movimiento.descripcion.like(f"%{buscar}%"))
    if mes:
        try:
            ini = datetime.strptime(mes, "%Y-%m")
        except ValueError:
            raise HTTPException(400, "El mes debe tener el formato AAAA-MM, por ejemplo 2026-12")
        q = q.filter(models.Movimiento.fecha >= ini, models.Movimiento.fecha < mes_siguiente(ini))
    return q.order_by(models.Movimiento.fecha.desc(), models.Movimiento.id.desc()).all()


@router.get("/{mid}", response_model=schemas.MovimientoOut)
def ver(mid: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    return obtener(db, u.id, mid)


@router.post("", status_code=201, response_model=schemas.MovimientoOut)
def crear(datos: schemas.MovimientoIn, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    validar_categoria(db, u.id, datos.categoria_id, datos.tipo)
    m = models.Movimiento(usuario_id=u.id, origen="MANUAL", **datos.model_dump())
    m.fecha = datos.fecha or datetime.now().replace(microsecond=0)
    db.add(m)
    db.commit()
    return m


@router.put("/{mid}", response_model=schemas.MovimientoOut)
def editar(mid: int, datos: schemas.MovimientoIn, u=Depends(seguridad.usuario_actual),
           db: Session = Depends(get_db)):
    m = obtener(db, u.id, mid)
    validar_categoria(db, u.id, datos.categoria_id, datos.tipo)
    for campo, valor in datos.model_dump().items():
        if campo == "fecha" and valor is None:
            continue
        setattr(m, campo, valor)
    db.commit()
    db.refresh(m)
    return m


@router.delete("/{mid}", status_code=204)
def borrar(mid: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    db.delete(obtener(db, u.id, mid))
    db.commit()
    return Response(status_code=204)
