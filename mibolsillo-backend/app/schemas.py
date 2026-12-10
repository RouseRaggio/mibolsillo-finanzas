"""Modelos Pydantic: lo que entra y sale por la API (snake_case, mensajes en español)."""
import re
from datetime import datetime

from pydantic import BaseModel, ConfigDict, field_validator

TIPOS = ("INGRESO", "GASTO")
EMAIL_RE = re.compile(r"^[A-Za-z0-9._%+\-]+@[A-Za-z0-9\-]+(\.[A-Za-z0-9\-]+)*\.[A-Za-z]{2,}$")


class Salida(BaseModel):
    model_config = ConfigDict(from_attributes=True)


# ---------- validadores reutilizables ----------
def _correo(v: str) -> str:
    v = (v or "").strip().lower()
    if not EMAIL_RE.match(v):
        raise ValueError("El correo no tiene un formato válido")
    return v


def _nombre(v: str) -> str:
    v = (v or "").strip()
    if not 1 <= len(v) <= 100:
        raise ValueError("El nombre debe tener entre 1 y 100 caracteres")
    return v


def _monto(v: int) -> int:
    if v <= 0:
        raise ValueError("El monto debe ser mayor que cero")
    return v


def _tipo(v: str) -> str:
    if v not in TIPOS:
        raise ValueError("El tipo debe ser INGRESO o GASTO")
    return v


def _clave_nueva(v: str) -> str:
    if len(v or "") < 8:
        raise ValueError("La contraseña debe tener al menos 8 caracteres")
    return v


def _sin_zona(v):
    return v.replace(tzinfo=None) if isinstance(v, datetime) else v


# ---------- auth / perfil ----------
class RegistroIn(BaseModel):
    nombre: str
    correo: str
    contrasena: str
    _v1 = field_validator("nombre")(_nombre)
    _v2 = field_validator("correo")(_correo)
    _v3 = field_validator("contrasena")(_clave_nueva)


class LoginIn(BaseModel):
    correo: str
    contrasena: str


class RecuperarIn(BaseModel):
    correo: str


class UsuarioOut(Salida):
    id: int
    nombre: str
    correo: str
    fecha_registro: datetime
    moneda: str
    notificaciones: bool
    modo_oscuro: bool


class AuthOut(BaseModel):
    token: str
    usuario: UsuarioOut


class PerfilIn(BaseModel):
    nombre: str
    correo: str
    _v1 = field_validator("nombre")(_nombre)
    _v2 = field_validator("correo")(_correo)


class ContrasenaIn(BaseModel):
    actual: str
    nueva: str
    _v = field_validator("nueva")(_clave_nueva)


class PreferenciasIn(BaseModel):
    notificaciones: bool
    modo_oscuro: bool


class MensajeOut(BaseModel):
    mensaje: str


# ---------- categorías ----------
class CategoriaIn(BaseModel):
    nombre: str
    tipo: str
    descripcion: str = ""
    color: str = "#7F8C8D"
    _v = field_validator("tipo")(_tipo)

    @field_validator("nombre")
    @classmethod
    def v_nombre(cls, v):
        v = (v or "").strip()
        if not 1 <= len(v) <= 50:
            raise ValueError("El nombre de la categoría debe tener entre 1 y 50 caracteres")
        return v

    @field_validator("color")
    @classmethod
    def v_color(cls, v):
        if not re.match(r"^#[0-9A-Fa-f]{6}$", v or ""):
            raise ValueError("El color debe tener el formato #RRGGBB")
        return v.upper()


class CategoriaOut(Salida):
    id: int
    nombre: str
    tipo: str
    descripcion: str
    color: str
    movimientos: int


# ---------- movimientos ----------
class MovimientoIn(BaseModel):
    tipo: str
    monto: int
    descripcion: str
    fecha: datetime | None = None
    categoria_id: int
    observaciones: str | None = None
    _v1 = field_validator("tipo")(_tipo)
    _v2 = field_validator("monto")(_monto)
    _v3 = field_validator("fecha")(_sin_zona)

    @field_validator("descripcion")
    @classmethod
    def v_desc(cls, v):
        v = (v or "").strip()
        if not 1 <= len(v) <= 100:
            raise ValueError("La descripción debe tener entre 1 y 100 caracteres")
        return v


class MovimientoOut(Salida):
    id: int
    tipo: str
    monto: int
    descripcion: str
    fecha: datetime
    categoria_id: int
    categoria_nombre: str
    categoria_color: str
    observaciones: str | None
    origen: str


# ---------- resumen / reportes ----------
class ResumenOut(BaseModel):
    saldo: int
    total_ingresos: int
    total_gastos: int
    mes: str
    recientes: list[MovimientoOut]
    detectados_pendientes: int
    alertas: list[str]


class BarraOut(BaseModel):
    etiqueta: str
    ingresos: int
    gastos: int


class PorCategoriaOut(BaseModel):
    categoria: str
    color: str
    total: int
    porcentaje: int


class ReporteOut(BaseModel):
    ingresos: int
    gastos: int
    saldo: int
    barras: list[BarraOut]
    por_categoria: list[PorCategoriaOut]


# ---------- metas ----------
class MetaIn(BaseModel):
    categoria_id: int
    limite: int

    @field_validator("limite")
    @classmethod
    def v_limite(cls, v):
        if v <= 0:
            raise ValueError("El límite debe ser mayor que cero")
        return v


class MetaOut(BaseModel):
    id: int
    categoria_id: int
    categoria_nombre: str
    limite: int
    gastado: int
    porcentaje: int


# ---------- SMS ----------
class RemitenteOut(Salida):
    id: int
    nombre: str
    remitente: str
    activo: bool


class SmsConfigIn(BaseModel):
    activa: bool
    modo: str

    @field_validator("modo")
    @classmethod
    def v_modo(cls, v):
        if v not in ("CONFIRMAR", "AUTOMATICO"):
            raise ValueError("El modo debe ser CONFIRMAR o AUTOMATICO")
        return v


class SmsConfigOut(BaseModel):
    activa: bool
    modo: str
    remitentes: list[RemitenteOut]


class RemitenteIn(BaseModel):
    nombre: str
    remitente: str

    @field_validator("nombre")
    @classmethod
    def v_nombre(cls, v):
        v = (v or "").strip()
        if not 2 <= len(v) <= 30:
            raise ValueError("El nombre debe tener entre 2 y 30 caracteres")
        return v

    @field_validator("remitente")
    @classmethod
    def v_remitente(cls, v):
        # Número corto del banco (890706), número largo (+573001234567) o nombre (Bancolombia)
        v = (v or "").strip().replace(" ", "")
        if not re.fullmatch(r"\+?[A-Za-z0-9]{3,20}", v):
            raise ValueError("El remitente debe tener entre 3 y 20 letras o números, sin espacios ni símbolos")
        return v


class RemitenteActivoIn(BaseModel):
    activo: bool


class DetectadoIn(BaseModel):
    hash: str
    banco: str
    tipo_movimiento: str
    monto: int
    comercio: str
    fecha: datetime
    ultimos_digitos: str | None = ""   # algunos SMS (Nequi) no traen tarjeta
    _v1 = field_validator("monto")(_monto)
    _v2 = field_validator("fecha")(_sin_zona)

    @field_validator("ultimos_digitos")
    @classmethod
    def v_digitos(cls, v):
        return v or ""

    @field_validator("hash", "banco", "comercio")
    @classmethod
    def v_no_vacio(cls, v):
        v = (v or "").strip()
        if not v:
            raise ValueError("El hash, el banco y el comercio son obligatorios")
        return v

    @field_validator("tipo_movimiento")
    @classmethod
    def v_tipo_mov(cls, v):
        if v not in ("COMPRA", "RETIRO", "TRANSFERENCIA", "PAGO"):
            raise ValueError("El tipo de movimiento debe ser COMPRA, RETIRO, TRANSFERENCIA o PAGO")
        return v


class DetectadoOut(Salida):
    id: int
    banco: str
    tipo_movimiento: str
    monto: int
    comercio: str
    fecha: datetime
    ultimos_digitos: str
    estado: str
    categoria_id: int | None
    categoria_nombre: str | None
    categoria_color: str | None


class ConfirmarIn(BaseModel):
    monto: int | None = None
    descripcion: str | None = None
    categoria_id: int
    fecha: datetime | None = None
    guardar_regla: bool = False

    @field_validator("monto")
    @classmethod
    def v_monto(cls, v):
        return v if v is None else _monto(v)

    _v3 = field_validator("fecha")(_sin_zona)


class RegistradosOut(BaseModel):
    registrados: int


# ---------- asistente ----------
class MensajeIn(BaseModel):
    mensaje: str

    @field_validator("mensaje")
    @classmethod
    def v_msg(cls, v):
        v = (v or "").strip()
        if not 1 <= len(v) <= 500:
            raise ValueError("El mensaje debe tener entre 1 y 500 caracteres")
        return v


class RespuestaAsistenteOut(BaseModel):
    respuesta: str
    movimiento_id: int | None
    sugerencias: list[str]


class MensajeChatOut(Salida):
    id: int
    rol: str
    texto: str
    fecha: datetime
    movimiento_id: int | None
