"""Metas de gasto por categoría."""
from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db
from ..servicios.resumen import metas_con_gasto
from .categorias import obtener as obtener_categoria

router = APIRouter(prefix="/metas", tags=["metas"])


@router.get("", response_model=list[schemas.MetaOut])
def listar(u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    return metas_con_gasto(db, u.id)


@router.post("", status_code=201, response_model=schemas.MetaOut)
def crear(datos: schemas.MetaIn, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    c = obtener_categoria(db, u.id, datos.categoria_id)
    if c.tipo != "GASTO":
        raise HTTPException(400, "Solo puedes crear metas para categorías de gasto")
    if db.query(models.Meta).filter_by(usuario_id=u.id, categoria_id=c.id).first():
        raise HTTPException(409, "Ya existe una meta para esa categoría")
    m = models.Meta(usuario_id=u.id, categoria_id=c.id, limite=datos.limite)
    db.add(m)
    db.commit()
    return next(x for x in metas_con_gasto(db, u.id) if x["id"] == m.id)


@router.delete("/{mid}", status_code=204)
def borrar(mid: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    m = db.query(models.Meta).filter_by(id=mid, usuario_id=u.id).first()
    if not m:
        raise HTTPException(404, "Meta no encontrada")
    db.delete(m)
    db.commit()
    return Response(status_code=204)
