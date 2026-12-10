"""Configuración de SMS, remitentes y gastos detectados."""
from datetime import datetime

from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db
from ..servicios.sugerencia import normalizar, sugerir_categoria
from .movimientos import validar_categoria

router = APIRouter(prefix="/sms", tags=["sms"])


def _config(db: Session, uid: int) -> models.SmsConfig:
    c = db.query(models.SmsConfig).filter_by(usuario_id=uid).first()
    if not c:
        c = models.SmsConfig(usuario_id=uid, activa=False, modo="CONFIRMAR")
        db.add(c)
        db.commit()
    return c


def _config_out(db: Session, uid: int) -> dict:
    c = _config(db, uid)
    rem = db.query(models.Remitente).filter_by(usuario_id=uid).order_by(models.Remitente.id).all()
    return {"activa": c.activa, "modo": c.modo, "remitentes": rem}


@router.get("/config", response_model=schemas.SmsConfigOut)
def ver_config(u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    return _config_out(db, u.id)


@router.put("/config", response_model=schemas.SmsConfigOut)
def editar_config(datos: schemas.SmsConfigIn, u=Depends(seguridad.usuario_actual),
                  db: Session = Depends(get_db)):
    c = _config(db, u.id)
    c.activa, c.modo = datos.activa, datos.modo
    db.commit()
    return _config_out(db, u.id)


@router.post("/remitentes", status_code=201, response_model=schemas.RemitenteOut)
def crear_remitente(datos: schemas.RemitenteIn, u=Depends(seguridad.usuario_actual),
                    db: Session = Depends(get_db)):
    if db.query(models.Remitente).filter_by(usuario_id=u.id, remitente=datos.remitente).first():
        raise HTTPException(409, "Ese remitente ya está en la lista")
    r = models.Remitente(usuario_id=u.id, activo=True, **datos.model_dump())
    db.add(r)
    db.commit()
    return r


@router.put("/remitentes/{rid}", response_model=schemas.RemitenteOut)
def activar_remitente(rid: int, datos: schemas.RemitenteActivoIn, u=Depends(seguridad.usuario_actual),
                      db: Session = Depends(get_db)):
    r = db.query(models.Remitente).filter_by(id=rid, usuario_id=u.id).first()
    if not r:
        raise HTTPException(404, "Remitente no encontrado")
    r.activo = datos.activo
    db.commit()
    return r


@router.delete("/remitentes/{rid}", status_code=204)
def eliminar_remitente(rid: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    r = db.query(models.Remitente).filter_by(id=rid, usuario_id=u.id).first()
    if not r:
        raise HTTPException(404, "Remitente no encontrado")
    db.delete(r)
    db.commit()
    return Response(status_code=204)


# ---------- detectados ----------
def _detectado(db: Session, uid: int, did: int) -> models.Detectado:
    d = db.query(models.Detectado).filter_by(id=did, usuario_id=uid).first()
    if not d:
        raise HTTPException(404, "Gasto detectado no encontrado")
    return d


def _registrar(db: Session, d: models.Detectado, categoria_id: int, monto=None,
               descripcion=None, fecha=None) -> models.Movimiento:
    """Crea el movimiento (origen SMS) y marca el detectado como REGISTRADO."""
    m = models.Movimiento(
        usuario_id=d.usuario_id, tipo="GASTO", monto=monto or d.monto,
        descripcion=((descripcion or "").strip() or d.comercio.title())[:100],
        fecha=fecha or d.fecha, categoria_id=categoria_id, origen="SMS")
    d.estado, d.categoria_id = "REGISTRADO", categoria_id
    db.add(m)
    return m


@router.post("/detectados", response_model=schemas.DetectadoOut)
def crear_detectado(datos: schemas.DetectadoIn, response: Response, u=Depends(seguridad.usuario_actual),
                    db: Session = Depends(get_db)):
    existente = db.query(models.Detectado).filter_by(usuario_id=u.id, hash=datos.hash).first()
    if existente:  # el mismo SMS llegó dos veces: no se duplica
        response.status_code = 200
        return existente
    cat = sugerir_categoria(db, u.id, datos.comercio)
    d = models.Detectado(usuario_id=u.id, estado="POR_REVISAR",
                         categoria_id=cat.id if cat else None, **datos.model_dump())
    db.add(d)
    if _config(db, u.id).modo == "AUTOMATICO" and cat:
        _registrar(db, d, cat.id)
    db.commit()
    response.status_code = 201
    return d


@router.get("/detectados", response_model=list[schemas.DetectadoOut])
def listar_detectados(estado: str | None = None, u=Depends(seguridad.usuario_actual),
                      db: Session = Depends(get_db)):
    q = db.query(models.Detectado).filter_by(usuario_id=u.id)
    if estado:
        if estado not in ("POR_REVISAR", "REGISTRADO", "IGNORADO"):
            raise HTTPException(400, "El estado debe ser POR_REVISAR, REGISTRADO o IGNORADO")
        q = q.filter_by(estado=estado)
    return q.order_by(models.Detectado.fecha.desc(), models.Detectado.id.desc()).all()


# Esta ruta va antes de /detectados/{id}/... para que no se confunda
@router.post("/detectados/confirmar-todos", response_model=schemas.RegistradosOut)
def confirmar_todos(u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    n = 0
    for d in db.query(models.Detectado).filter_by(usuario_id=u.id, estado="POR_REVISAR").all():
        cat_id = d.categoria_id
        if not cat_id:
            cat = sugerir_categoria(db, u.id, d.comercio)
            cat_id = cat.id if cat else None
        if cat_id:
            _registrar(db, d, cat_id)
            n += 1
    db.commit()
    return {"registrados": n}


@router.get("/detectados/{did}", response_model=schemas.DetectadoOut)
def ver_detectado(did: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    return _detectado(db, u.id, did)


@router.post("/detectados/{did}/confirmar", response_model=schemas.MovimientoOut)
def confirmar(did: int, datos: schemas.ConfirmarIn, u=Depends(seguridad.usuario_actual),
              db: Session = Depends(get_db)):
    d = _detectado(db, u.id, did)
    if d.estado != "POR_REVISAR":
        raise HTTPException(409, "Este gasto ya fue procesado")
    validar_categoria(db, u.id, datos.categoria_id, "GASTO")
    descripcion = (datos.descripcion or "").strip()
    if len(descripcion) > 100:
        raise HTTPException(400, "La descripción debe tener entre 1 y 100 caracteres")
    m = _registrar(db, d, datos.categoria_id, datos.monto, descripcion, datos.fecha)
    if datos.guardar_regla:  # recordar comercio -> categoría
        clave = normalizar(d.comercio)
        regla = db.query(models.ReglaComercio).filter_by(usuario_id=u.id, comercio=clave).first()
        if regla:
            regla.categoria_id = datos.categoria_id
        else:
            db.add(models.ReglaComercio(usuario_id=u.id, comercio=clave, categoria_id=datos.categoria_id))
    db.commit()
    return m


@router.post("/detectados/{did}/ignorar", status_code=204)
def ignorar(did: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    d = _detectado(db, u.id, did)
    if d.estado == "REGISTRADO":
        raise HTTPException(409, "Este gasto ya fue registrado")
    d.estado = "IGNORADO"
    db.commit()
    return Response(status_code=204)
