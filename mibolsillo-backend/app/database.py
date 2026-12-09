"""Conexión a MySQL con SQLAlchemy."""
import os

from sqlalchemy import create_engine, text
from sqlalchemy.engine import make_url
from sqlalchemy.orm import declarative_base, sessionmaker

DB_URL = os.getenv("DB_URL", "mysql+pymysql://root:@localhost:3306/mibolsillo?charset=utf8mb4")

engine = create_engine(DB_URL, pool_pre_ping=True)
SessionLocal = sessionmaker(bind=engine, autoflush=False)
Base = declarative_base()


def crear_base_si_no_existe():
    """Crea la base de datos (utf8mb4) si todavía no existe. No toca otras bases."""
    url = make_url(DB_URL)
    if not url.drivername.startswith("mysql") or not url.database:
        return
    sin_base = create_engine(url.set(database="information_schema"), isolation_level="AUTOCOMMIT")
    with sin_base.connect() as con:
        con.execute(text(
            f"CREATE DATABASE IF NOT EXISTS `{url.database}` "
            "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"))
    sin_base.dispose()


def get_db():
    """Dependencia de FastAPI: una sesión por petición."""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
