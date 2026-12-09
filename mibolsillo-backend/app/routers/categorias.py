"""CRUD de categorías (cada usuario ve solo las suyas)."""
from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy import func
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db

router = APIRouter(prefix="/categorias", tags=["categorias"])


def a_salida(db: Session, c: models.Categoria) -> dict:
    n = db.query(func.count(models.Movimiento.id)).filter_by(categoria_id=c.id).scalar()
    return {"id": c.id, "nombre": c.nombre, "tipo": c.tipo, "descripcion": c.descripcion,
            "color": c.color, "movimientos": n}


def obtener(db: Session, uid: int, cid: int) -> models.Categoria:
    c = db.query(models.Categoria).filter_by(id=cid, usuario_id=uid).first()
    if not c:
        raise HTTPException(404, "Categoría no encontrada")
    return c


def _nombre_libre(db, uid, datos, excluir_id=None):
    q = db.query(models.Categoria).filter_by(usuario_id=uid, nombre=datos.nombre, tipo=datos.tipo)
    if excluir_id:
        q = q.filter(models.Categoria.id != excluir_id)
    if q.first():
        raise HTTPException(409, "Ya tienes una categoría con ese nombre y tipo")


@router.get("", response_model=list[schemas.CategoriaOut])
def listar(tipo: str | None = None, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    q = db.query(models.Categoria).filter_by(usuario_id=u.id)
    if tipo:
        if tipo not in schemas.TIPOS:
            raise HTTPException(400, "El tipo debe ser INGRESO o GASTO")
        q = q.filter_by(tipo=tipo)
    return [a_salida(db, c) for c in q.order_by(models.Categoria.id).all()]


@router.post("", status_code=201, response_model=schemas.CategoriaOut)
def crear(datos: schemas.CategoriaIn, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    _nombre_libre(db, u.id, datos)
    c = models.Categoria(usuario_id=u.id, **datos.model_dump())
    db.add(c)
    db.commit()
    return a_salida(db, c)


@router.put("/{cid}", response_model=schemas.CategoriaOut)
def editar(cid: int, datos: schemas.CategoriaIn, u=Depends(seguridad.usuario_actual),
           db: Session = Depends(get_db)):
    c = obtener(db, u.id, cid)
    _nombre_libre(db, u.id, datos, cid)
    if datos.tipo != c.tipo and a_salida(db, c)["movimientos"] > 0:
        raise HTTPException(409, "No puedes cambiar el tipo de una categoría con movimientos")
    for campo, valor in datos.model_dump().items():
        setattr(c, campo, valor)
    db.commit()
    return a_salida(db, c)


@router.delete("/{cid}", status_code=204)
def borrar(cid: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    c = obtener(db, u.id, cid)
    if a_salida(db, c)["movimientos"] > 0:
        raise HTTPException(409, "No se puede eliminar: la categoría tiene movimientos")
    # Metas y reglas de esa categoría no tienen sentido sin ella
    db.query(models.Meta).filter_by(categoria_id=cid).delete()
    db.query(models.ReglaComercio).filter_by(categoria_id=cid).delete()
    db.query(models.Detectado).filter_by(categoria_id=cid).update({"categoria_id": None})
    db.delete(c)
    db.commit()
    return Response(status_code=204)
