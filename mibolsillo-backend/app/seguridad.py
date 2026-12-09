"""Contraseñas (PBKDF2 + sal), tokens y la dependencia que identifica al usuario."""
import hashlib
import hmac
import secrets

from fastapi import Depends, Header, HTTPException
from sqlalchemy.orm import Session

from . import models
from .database import get_db

ITERACIONES = 200_000


def hash_contrasena(contrasena: str, sal: str | None = None) -> tuple[str, str]:
    """Devuelve (hash, sal) en hexadecimal."""
    sal = sal or secrets.token_hex(16)
    h = hashlib.pbkdf2_hmac("sha256", contrasena.encode(), bytes.fromhex(sal), ITERACIONES)
    return h.hex(), sal


def verificar_contrasena(contrasena: str, hash_guardado: str, sal: str) -> bool:
    return hmac.compare_digest(hash_contrasena(contrasena, sal)[0], hash_guardado)


def crear_token() -> str:
    return secrets.token_hex(32)


def usuario_actual(authorization: str | None = Header(default=None),
                   db: Session = Depends(get_db)) -> models.Usuario:
    """Lee 'Authorization: Bearer <token>' y devuelve el usuario; 401 si no sirve."""
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(401, "Debes iniciar sesión")
    token = authorization[7:].strip()
    sesion = db.query(models.Sesion).filter_by(token=token).first()
    if not sesion:
        raise HTTPException(401, "Sesión inválida o vencida")
    return db.get(models.Usuario, sesion.usuario_id)
