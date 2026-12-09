"""MiBolsillo - API REST con FastAPI.  Arranque: uvicorn app.main:app --host 0.0.0.0 --port 8000"""
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from . import models  # noqa: F401  (registra las tablas)
from .database import Base, crear_base_si_no_existe, engine
from .routers import asistente, auth, categorias, metas, movimientos, perfil, reportes, sms


@asynccontextmanager
async def ciclo_de_vida(app: FastAPI):
    crear_base_si_no_existe()
    Base.metadata.create_all(engine)
    yield


app = FastAPI(title="MiBolsillo API", lifespan=ciclo_de_vida)


@app.exception_handler(RequestValidationError)
async def error_validacion(request: Request, exc: RequestValidationError):
    """Los errores de validación salen como 400 {"detail": "mensaje en español"}."""
    e = exc.errors()[0]
    campo = str(e["loc"][-1]) if e["loc"] else "cuerpo"
    if e["type"] == "missing":
        msg = f"Falta el campo '{campo}'"
    elif e["type"] == "value_error":
        msg = str(e["msg"]).removeprefix("Value error, ")
    else:
        msg = f"El valor del campo '{campo}' no es válido"
    return JSONResponse(status_code=400, content={"detail": msg})


for r in (auth, perfil, reportes, movimientos, categorias, sms, asistente, metas):
    app.include_router(r.router)
