"""Tablas de la base de datos (SQLAlchemy ORM)."""
from datetime import datetime

from sqlalchemy import (BigInteger, Boolean, DateTime, ForeignKey, String, Text,
                        UniqueConstraint)
from sqlalchemy.orm import Mapped, mapped_column, relationship

from .database import Base

CASCADE = "CASCADE"


class Usuario(Base):
    __tablename__ = "usuarios"
    id: Mapped[int] = mapped_column(primary_key=True)
    nombre: Mapped[str] = mapped_column(String(100))
    correo: Mapped[str] = mapped_column(String(150), unique=True)
    contrasena_hash: Mapped[str] = mapped_column(String(128))
    sal: Mapped[str] = mapped_column(String(64))
    fecha_registro: Mapped[datetime] = mapped_column(DateTime, default=datetime.now)
    moneda: Mapped[str] = mapped_column(String(10), default="COP")
    notificaciones: Mapped[bool] = mapped_column(Boolean, default=True)
    modo_oscuro: Mapped[bool] = mapped_column(Boolean, default=False)


class Sesion(Base):
    """Un token por inicio de sesión."""
    __tablename__ = "sesiones"
    id: Mapped[int] = mapped_column(primary_key=True)
    token: Mapped[str] = mapped_column(String(64), unique=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE))
    creada: Mapped[datetime] = mapped_column(DateTime, default=datetime.now)


class Categoria(Base):
    __tablename__ = "categorias"
    __table_args__ = (UniqueConstraint("usuario_id", "nombre", "tipo"),)
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE))
    nombre: Mapped[str] = mapped_column(String(50))
    tipo: Mapped[str] = mapped_column(String(10))  # INGRESO | GASTO
    descripcion: Mapped[str] = mapped_column(String(200), default="")
    color: Mapped[str] = mapped_column(String(9), default="#7F8C8D")


class Movimiento(Base):
    __tablename__ = "movimientos"
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE), index=True)
    tipo: Mapped[str] = mapped_column(String(10))
    monto: Mapped[int] = mapped_column(BigInteger)
    descripcion: Mapped[str] = mapped_column(String(100))
    fecha: Mapped[datetime] = mapped_column(DateTime, index=True)
    categoria_id: Mapped[int] = mapped_column(ForeignKey("categorias.id", ondelete=CASCADE))
    observaciones: Mapped[str | None] = mapped_column(Text, nullable=True)
    origen: Mapped[str] = mapped_column(String(12), default="MANUAL")  # MANUAL | SMS | ASISTENTE
    categoria: Mapped[Categoria] = relationship(lazy="joined")

    # Campos "planos" que pide el contrato
    @property
    def categoria_nombre(self):
        return self.categoria.nombre

    @property
    def categoria_color(self):
        return self.categoria.color


class Meta(Base):
    """Límite mensual de gasto por categoría."""
    __tablename__ = "metas"
    __table_args__ = (UniqueConstraint("usuario_id", "categoria_id"),)
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE))
    categoria_id: Mapped[int] = mapped_column(ForeignKey("categorias.id", ondelete=CASCADE))
    limite: Mapped[int] = mapped_column(BigInteger)
    categoria: Mapped[Categoria] = relationship(lazy="joined")


class SmsConfig(Base):
    __tablename__ = "sms_config"
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE), unique=True)
    activa: Mapped[bool] = mapped_column(Boolean, default=False)
    modo: Mapped[str] = mapped_column(String(12), default="CONFIRMAR")  # CONFIRMAR | AUTOMATICO


class Remitente(Base):
    __tablename__ = "remitentes"
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE))
    nombre: Mapped[str] = mapped_column(String(50))
    remitente: Mapped[str] = mapped_column(String(30))
    activo: Mapped[bool] = mapped_column(Boolean, default=True)


class Detectado(Base):
    """Gasto detectado en un SMS bancario."""
    __tablename__ = "detectados"
    __table_args__ = (UniqueConstraint("usuario_id", "hash"),)
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE))
    hash: Mapped[str] = mapped_column(String(100))
    banco: Mapped[str] = mapped_column(String(50))
    tipo_movimiento: Mapped[str] = mapped_column(String(15))
    monto: Mapped[int] = mapped_column(BigInteger)
    comercio: Mapped[str] = mapped_column(String(150))
    fecha: Mapped[datetime] = mapped_column(DateTime)
    ultimos_digitos: Mapped[str] = mapped_column(String(10), default="")
    estado: Mapped[str] = mapped_column(String(12), default="POR_REVISAR")
    categoria_id: Mapped[int | None] = mapped_column(
        ForeignKey("categorias.id", ondelete="SET NULL"), nullable=True)
    categoria: Mapped[Categoria | None] = relationship(lazy="joined")

    @property
    def categoria_nombre(self):
        return self.categoria.nombre if self.categoria else None

    @property
    def categoria_color(self):
        return self.categoria.color if self.categoria else None


class ReglaComercio(Base):
    """Recuerda a qué categoría va cada comercio (por usuario)."""
    __tablename__ = "reglas_comercio"
    __table_args__ = (UniqueConstraint("usuario_id", "comercio"),)
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE))
    comercio: Mapped[str] = mapped_column(String(150))  # en minúsculas
    categoria_id: Mapped[int] = mapped_column(ForeignKey("categorias.id", ondelete=CASCADE))


class MensajeChat(Base):
    __tablename__ = "mensajes_chat"
    id: Mapped[int] = mapped_column(primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id", ondelete=CASCADE), index=True)
    rol: Mapped[str] = mapped_column(String(10))  # usuario | asistente
    texto: Mapped[str] = mapped_column(Text)
    fecha: Mapped[datetime] = mapped_column(DateTime, default=datetime.now)
    movimiento_id: Mapped[int | None] = mapped_column(BigInteger, nullable=True)
