"""Registro, login, recuperación (simulada) y logout."""
from fastapi import APIRouter, Depends, Header, HTTPException, Response
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db
from ..servicios.inicial import crear_datos_iniciales

router = APIRouter(prefix="/auth", tags=["auth"])


def _sesion(db: Session, usuario: models.Usuario) -> dict:
    token = seguridad.crear_token()
    db.add(models.Sesion(token=token, usuario_id=usuario.id))
    db.commit()
    return {"token": token, "usuario": usuario}


@router.post("/registro", status_code=201, response_model=schemas.AuthOut)
def registro(datos: schemas.RegistroIn, db: Session = Depends(get_db)):
    if db.query(models.Usuario).filter_by(correo=datos.correo).first():
        raise HTTPException(409, "Ya existe una cuenta con ese correo")
    h, sal = seguridad.hash_contrasena(datos.contrasena)
    usuario = models.Usuario(nombre=datos.nombre, correo=datos.correo, contrasena_hash=h, sal=sal)
    db.add(usuario)
    db.flush()
    crear_datos_iniciales(db, usuario.id)
    return _sesion(db, usuario)


@router.post("/login", response_model=schemas.AuthOut)
def login(datos: schemas.LoginIn, db: Session = Depends(get_db)):
    usuario = db.query(models.Usuario).filter_by(correo=datos.correo.strip().lower()).first()
    if not usuario or not seguridad.verificar_contrasena(
            datos.contrasena, usuario.contrasena_hash, usuario.sal):
        raise HTTPException(401, "Correo o contraseña incorrectos")
    return _sesion(db, usuario)


@router.post("/recuperar", response_model=schemas.MensajeOut)
def recuperar(datos: schemas.RecuperarIn):
    # Simulado: no se envía ningún correo
    return {"mensaje": "Si el correo está registrado, recibirás instrucciones para recuperar tu contraseña"}


@router.post("/logout", status_code=204)
def logout(authorization: str | None = Header(default=None), db: Session = Depends(get_db),
           _: models.Usuario = Depends(seguridad.usuario_actual)):
    db.query(models.Sesion).filter_by(token=authorization[7:].strip()).delete()
    db.commit()
    return Response(status_code=204)
