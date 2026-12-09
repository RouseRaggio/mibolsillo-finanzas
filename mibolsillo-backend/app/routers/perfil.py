"""Datos del usuario, contraseña y preferencias."""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db

router = APIRouter(prefix="/perfil", tags=["perfil"], dependencies=[Depends(seguridad.usuario_actual)])


@router.get("", response_model=schemas.UsuarioOut)
def ver(u: models.Usuario = Depends(seguridad.usuario_actual)):
    return u


@router.put("", response_model=schemas.UsuarioOut)
def editar(datos: schemas.PerfilIn, u: models.Usuario = Depends(seguridad.usuario_actual),
           db: Session = Depends(get_db)):
    otro = db.query(models.Usuario).filter(models.Usuario.correo == datos.correo,
                                           models.Usuario.id != u.id).first()
    if otro:
        raise HTTPException(409, "Ya existe una cuenta con ese correo")
    u.nombre, u.correo = datos.nombre, datos.correo
    db.commit()
    return u


@router.put("/contrasena", response_model=schemas.MensajeOut)
def cambiar_contrasena(datos: schemas.ContrasenaIn, u: models.Usuario = Depends(seguridad.usuario_actual),
                       db: Session = Depends(get_db)):
    if not seguridad.verificar_contrasena(datos.actual, u.contrasena_hash, u.sal):
        raise HTTPException(400, "La contraseña actual es incorrecta")
    u.contrasena_hash, u.sal = seguridad.hash_contrasena(datos.nueva)
    db.commit()
    return {"mensaje": "Contraseña actualizada"}


@router.put("/preferencias", response_model=schemas.UsuarioOut)
def preferencias(datos: schemas.PreferenciasIn, u: models.Usuario = Depends(seguridad.usuario_actual),
                 db: Session = Depends(get_db)):
    u.notificaciones, u.modo_oscuro = datos.notificaciones, datos.modo_oscuro
    db.commit()
    return u
