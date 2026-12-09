"""Chat con Bolsi, historial y deshacer."""
from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db
from ..servicios import asistente as bolsi

router = APIRouter(prefix="/asistente", tags=["asistente"])


@router.post("/mensaje", response_model=schemas.RespuestaAsistenteOut)
def mensaje(datos: schemas.MensajeIn, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    r = bolsi.responder(db, u.id, datos.mensaje)  # 503 si falta la clave o Gemini falla
    db.add(models.MensajeChat(usuario_id=u.id, rol="usuario", texto=datos.mensaje))
    db.flush()
    db.add(models.MensajeChat(usuario_id=u.id, rol="asistente", texto=r["respuesta"],
                              movimiento_id=r["movimiento_id"]))
    db.commit()
    return r


@router.get("/historial", response_model=list[schemas.MensajeChatOut])
def historial(u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    return db.query(models.MensajeChat).filter_by(usuario_id=u.id).order_by(models.MensajeChat.id).all()


@router.delete("/historial", status_code=204)
def borrar_historial(u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    db.query(models.MensajeChat).filter_by(usuario_id=u.id).delete()
    db.commit()
    return Response(status_code=204)


@router.post("/deshacer/{movimiento_id}", status_code=204)
def deshacer(movimiento_id: int, u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    m = db.query(models.Movimiento).filter_by(id=movimiento_id, usuario_id=u.id, origen="ASISTENTE").first()
    if not m:
        raise HTTPException(404, "Movimiento del asistente no encontrado")
    db.delete(m)
    db.query(models.MensajeChat).filter_by(usuario_id=u.id, movimiento_id=movimiento_id) \
        .update({"movimiento_id": None})
    db.commit()
    return Response(status_code=204)
